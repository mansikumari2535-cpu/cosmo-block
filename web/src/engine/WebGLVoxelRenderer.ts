import { WebGameSession } from 'cosmo-shared';
import { cosmoBridge } from '../bridge/sharedBridge';
import type { AtmosphereState, GraphicsQuality } from '../types/cosmo';

interface GpuChunk {
  opaqueVbo: WebGLBuffer | null;
  opaqueIbo: WebGLBuffer | null;
  opaqueCount: number;
  transVbo: WebGLBuffer | null;
  transIbo: WebGLBuffer | null;
  transCount: number;
}

interface ShaderProg {
  program: WebGLProgram;
  attrib: (name: string) => number;
  uniform: (name: string) => WebGLUniformLocation | null;
}

function mat4Identity(out: Float32Array) {
  out.fill(0);
  out[0] = 1;
  out[5] = 1;
  out[10] = 1;
  out[15] = 1;
}

function mat4Translate(m: Float32Array, x: number, y: number, z: number) {
  m[12] += m[0] * x + m[4] * y + m[8] * z;
  m[13] += m[1] * x + m[5] * y + m[9] * z;
  m[14] += m[2] * x + m[6] * y + m[10] * z;
  m[15] += m[3] * x + m[7] * y + m[11] * z;
}

function mat4Scale(m: Float32Array, sx: number, sy: number, sz: number) {
  m[0] *= sx; m[1] *= sx; m[2] *= sx; m[3] *= sx;
  m[4] *= sy; m[5] *= sy; m[6] *= sy; m[7] *= sy;
  m[8] *= sz; m[9] *= sz; m[10] *= sz; m[11] *= sz;
}

function mat4RotateAxis(m: Float32Array, angleDeg: number, ax: number, ay: number, az: number) {
  const rad = (angleDeg * Math.PI) / 180;
  let len = Math.hypot(ax, ay, az);
  if (len < 1e-5) return;
  const x = ax / len;
  const y = ay / len;
  const z = az / len;
  const s = Math.sin(rad);
  const c = Math.cos(rad);
  const nc = 1 - c;

  const r = new Float32Array(16);
  r[0] = x * x * nc + c;     r[4] = x * y * nc - z * s; r[8] = x * z * nc + y * s;  r[12] = 0;
  r[1] = y * x * nc + z * s; r[5] = y * y * nc + c;     r[9] = y * z * nc - x * s;  r[13] = 0;
  r[2] = z * x * nc - y * s; r[6] = z * y * nc + x * s; r[10] = z * z * nc + c;     r[14] = 0;
  r[3] = 0;                  r[7] = 0;                  r[11] = 0;                  r[15] = 1;

  const tmp = new Float32Array(16);
  mat4Multiply(tmp, m, r);
  m.set(tmp);
}

function mat4Multiply(out: Float32Array, lhs: Float32Array, rhs: Float32Array) {
  for (let col = 0; col < 4; col++) {
    const rOff = col * 4;
    for (let row = 0; row < 4; row++) {
      out[rOff + row] =
        lhs[row] * rhs[rOff] +
        lhs[row + 4] * rhs[rOff + 1] +
        lhs[row + 8] * rhs[rOff + 2] +
        lhs[row + 12] * rhs[rOff + 3];
    }
  }
}

const SKY_VS = `
  uniform mat4 uMvp;
  attribute vec3 aPos;
  varying vec3 vDir;
  void main() {
    vDir = normalize(aPos);
    gl_Position = uMvp * vec4(aPos, 1.0);
  }
`;

const SKY_FS = `
  precision mediump float;
  uniform vec3 uZenithColor;
  uniform vec3 uHorizonColor;
  uniform vec3 uGlowColor;
  uniform vec3 uSunDir;
  uniform float uGlowStrength;
  varying vec3 vDir;
  void main() {
    vec3 dir = normalize(vDir);
    float h = clamp(dir.y, 0.0, 1.0);
    float horizonCurve = pow(1.0 - h, 2.1);
    vec3 sky = mix(uZenithColor, uHorizonColor, horizonCurve);
    float sunAlign = max(dot(dir, normalize(uSunDir)), 0.0);
    float sunGlow = pow(sunAlign, 5.0) * uGlowStrength * (0.45 + 0.55 * horizonCurve);
    sky = mix(sky, uGlowColor, clamp(sunGlow, 0.0, 0.85));
    gl_FragColor = vec4(sky, 1.0);
  }
`;

const WORLD_VS = `
  uniform mat4 uMvp;
  attribute vec3 aPos;
  attribute vec2 aUv;
  attribute vec4 aColor;
  varying vec2 vUv;
  varying vec4 vColor;
  varying vec3 vWorldPos;
  void main() {
    vUv = aUv;
    vColor = aColor;
    vWorldPos = aPos;
    gl_Position = uMvp * vec4(aPos, 1.0);
  }
`;

const WORLD_FS = `
  precision mediump float;
  uniform sampler2D uTexture;
  uniform vec3 uViewPos;
  uniform vec3 uFogColor;
  uniform float uFogDensity;
  uniform vec3 uAmbientLight;
  varying vec2 vUv;
  varying vec4 vColor;
  varying vec3 vWorldPos;
  void main() {
    vec4 tex = texture2D(uTexture, vUv);
    if (tex.a * vColor.a < 0.08) discard;
    vec3 lit = tex.rgb * vColor.rgb * uAmbientLight;
    float dist = length(vWorldPos - uViewPos);
    float fogFactor = clamp(1.0 - exp(-pow(dist * uFogDensity, 2.0)), 0.0, 1.0);
    vec3 finalCol = mix(lit, uFogColor, fogFactor);
    gl_FragColor = vec4(finalCol, tex.a * vColor.a);
  }
`;

const ENTITY_VS = `
  uniform mat4 uMvp;
  uniform mat4 uModel;
  uniform vec4 uTexRect;
  attribute vec3 aPos;
  attribute vec3 aNormal;
  attribute vec2 aUv;
  varying vec3 vNormal;
  varying vec2 vUv;
  void main() {
    vNormal = normalize((uModel * vec4(aNormal, 0.0)).xyz);
    vUv = uTexRect.xy + aUv * uTexRect.zw;
    gl_Position = uMvp * vec4(aPos, 1.0);
  }
`;

const ENTITY_FS = `
  precision mediump float;
  uniform sampler2D uTexture;
  uniform vec4 uColor;
  uniform vec3 uLightDir;
  uniform vec3 uAmbientLight;
  uniform float uUnlit;
  uniform float uUseTexture;
  varying vec3 vNormal;
  varying vec2 vUv;
  void main() {
    vec4 base = uColor;
    if (uUseTexture > 0.5) {
      vec4 tex = texture2D(uTexture, vUv);
      base = vec4(tex.rgb * uColor.rgb, tex.a * uColor.a);
    }
    if (base.a < 0.1) discard;
    if (uUnlit > 0.5) {
      gl_FragColor = base;
      return;
    }
    vec3 n = normalize(vNormal);
    float diff = max(dot(n, normalize(uLightDir)), 0.0);
    float shade = 0.44 + 0.56 * diff;
    gl_FragColor = vec4(base.rgb * uAmbientLight * shade, base.a);
  }
`;

const FLAT_VS = `
  uniform mat4 uMvp;
  attribute vec3 aPos;
  void main() {
    gl_Position = uMvp * vec4(aPos, 1.0);
    gl_PointSize = 3.0;
  }
`;

const FLAT_FS = `
  precision mediump float;
  uniform vec4 uColor;
  void main() {
    gl_FragColor = uColor;
  }
`;

export class WebGLVoxelRenderer {
  private gl: WebGLRenderingContext;
  private skyShader: ShaderProg;
  private worldShader: ShaderProg;
  private entityShader: ShaderProg;
  private flatShader: ShaderProg;

  private blockAtlasTex: WebGLTexture | null = null;
  private itemAtlasTex: WebGLTexture | null = null;
  private mobAtlasTex: WebGLTexture | null = null;

  private cubeVbo: WebGLBuffer | null = null;
  private cubeIbo: WebGLBuffer | null = null;
  private wireVbo: WebGLBuffer | null = null;
  private starVbo: WebGLBuffer | null = null;
  private starCount = 320;
  private skyVbo: WebGLBuffer | null = null;
  private skyIbo: WebGLBuffer | null = null;
  private skyIndexCount = 0;

  private chunks = new Map<string, GpuChunk>();
  private currentPlanetId = '';

  private modelMatrix = new Float32Array(16);
  private mvpMatrix = new Float32Array(16);

  constructor(canvas: HTMLCanvasElement) {
    const gl = canvas.getContext('webgl', { antialias: false, alpha: false }) ||
      (canvas.getContext('webgl2', { antialias: false, alpha: false }) as unknown as WebGLRenderingContext);
    if (!gl) {
      throw new Error('WebGL is not supported in this browser.');
    }
    this.gl = gl;
    gl.enable(gl.DEPTH_TEST);
    gl.enable(gl.CULL_FACE);
    gl.cullFace(gl.BACK);

    this.skyShader = this.compileProgram(SKY_VS, SKY_FS);
    this.worldShader = this.compileProgram(WORLD_VS, WORLD_FS);
    this.entityShader = this.compileProgram(ENTITY_VS, ENTITY_FS);
    this.flatShader = this.compileProgram(FLAT_VS, FLAT_FS);

    this.uploadBlockAtlas();
    this.uploadItemAtlas();
    this.uploadMobAtlas();
    this.initStaticGeometry();
  }

  private compileShader(type: number, source: string): WebGLShader {
    const gl = this.gl;
    const shader = gl.createShader(type);
    if (!shader) throw new Error('Failed to create shader');
    gl.shaderSource(shader, source);
    gl.compileShader(shader);
    if (!gl.getShaderParameter(shader, gl.COMPILE_STATUS)) {
      const log = gl.getShaderInfoLog(shader);
      gl.deleteShader(shader);
      throw new Error(`Shader error: ${log}`);
    }
    return shader;
  }

  private compileProgram(vsSrc: string, fsSrc: string): ShaderProg {
    const gl = this.gl;
    const vs = this.compileShader(gl.VERTEX_SHADER, vsSrc);
    const fs = this.compileShader(gl.FRAGMENT_SHADER, fsSrc);
    const program = gl.createProgram();
    if (!program) throw new Error('Failed to create program');
    gl.attachShader(program, vs);
    gl.attachShader(program, fs);
    gl.linkProgram(program);
    if (!gl.getProgramParameter(program, gl.LINK_STATUS)) {
      const log = gl.getProgramInfoLog(program);
      throw new Error(`Program link error: ${log}`);
    }
    const attribCache = new Map<string, number>();
    const uniformCache = new Map<string, WebGLUniformLocation | null>();
    return {
      program,
      attrib: (name) => {
        let loc = attribCache.get(name);
        if (loc === undefined) {
          loc = gl.getAttribLocation(program, name);
          attribCache.set(name, loc);
        }
        return loc;
      },
      uniform: (name) => {
        if (!uniformCache.has(name)) {
          uniformCache.set(name, gl.getUniformLocation(program, name));
        }
        return uniformCache.get(name) ?? null;
      },
    };
  }

  private uploadBlockAtlas() {
    const gl = this.gl;
    const w = cosmoBridge.getBlockAtlasWidth();
    const h = cosmoBridge.getBlockAtlasHeight();
    const signed = cosmoBridge.getBlockAtlasRgba();
    const rgba = new Uint8Array(signed.buffer, signed.byteOffset, signed.byteLength);

    const tex = gl.createTexture();
    gl.bindTexture(gl.TEXTURE_2D, tex);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.NEAREST);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.NEAREST);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, w, h, 0, gl.RGBA, gl.UNSIGNED_BYTE, rgba);
    this.blockAtlasTex = tex;
  }

  private uploadItemAtlas() {
    const gl = this.gl;
    const w = cosmoBridge.getItemAtlasWidth();
    const h = cosmoBridge.getItemAtlasHeight();
    const signed = cosmoBridge.getItemAtlasRgba();
    const rgba = new Uint8Array(signed.buffer, signed.byteOffset, signed.byteLength);

    const tex = gl.createTexture();
    gl.bindTexture(gl.TEXTURE_2D, tex);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.NEAREST);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.NEAREST);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, w, h, 0, gl.RGBA, gl.UNSIGNED_BYTE, rgba);
    this.itemAtlasTex = tex;
  }

  private uploadMobAtlas() {
    const gl = this.gl;
    const size = cosmoBridge.getMobAtlasSize();
    const signed = cosmoBridge.getMobAtlasRgba();
    const rgba = new Uint8Array(signed.buffer, signed.byteOffset, signed.byteLength);

    const tex = gl.createTexture();
    gl.bindTexture(gl.TEXTURE_2D, tex);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.NEAREST);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.NEAREST);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, size, size, 0, gl.RGBA, gl.UNSIGNED_BYTE, rgba);
    this.mobAtlasTex = tex;
  }

  private initStaticGeometry() {
    const gl = this.gl;
    const h = 0.5;
    const cubeData = new Float32Array([
      -h, -h,  h, 0, 0,  1, 0, 1,   h, -h,  h, 0, 0,  1, 1, 1,   h,  h,  h, 0, 0,  1, 1, 0,  -h,  h,  h, 0, 0,  1, 0, 0,
       h, -h, -h, 0, 0, -1, 0, 1,  -h, -h, -h, 0, 0, -1, 1, 1,  -h,  h, -h, 0, 0, -1, 1, 0,   h,  h, -h, 0, 0, -1, 0, 0,
       h, -h,  h, 1, 0,  0, 0, 1,   h, -h, -h, 1, 0,  0, 1, 1,   h,  h, -h, 1, 0,  0, 1, 0,   h,  h,  h, 1, 0,  0, 0, 0,
      -h, -h, -h,-1, 0,  0, 0, 1,  -h, -h,  h,-1, 0,  0, 1, 1,  -h,  h,  h,-1, 0,  0, 1, 0,  -h,  h, -h,-1, 0,  0, 0, 0,
      -h,  h,  h, 0, 1,  0, 0, 1,   h,  h,  h, 0, 1,  0, 1, 1,   h,  h, -h, 0, 1,  0, 1, 0,  -h,  h, -h, 0, 1,  0, 0, 0,
      -h, -h, -h, 0,-1,  0, 0, 1,   h, -h, -h, 0,-1,  0, 1, 1,   h, -h,  h, 0,-1,  0, 1, 0,  -h, -h,  h, 0,-1,  0, 0, 0,
    ]);
    const cubeIndices = new Uint16Array([
      0, 1, 2, 0, 2, 3,   4, 5, 6, 4, 6, 7,
      8, 9, 10, 8, 10, 11, 12, 13, 14, 12, 14, 15,
      16, 17, 18, 16, 18, 19, 20, 21, 22, 20, 22, 23,
    ]);
    this.cubeVbo = gl.createBuffer();
    this.cubeIbo = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, this.cubeVbo);
    gl.bufferData(gl.ARRAY_BUFFER, cubeData, gl.STATIC_DRAW);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, this.cubeIbo);
    gl.bufferData(gl.ELEMENT_ARRAY_BUFFER, cubeIndices, gl.STATIC_DRAW);

    const wireVerts = new Float32Array([
      -h,-h,-h, h,-h,-h,  h,-h,-h, h,-h,h,  h,-h,h, -h,-h,h,  -h,-h,h, -h,-h,-h,
      -h, h,-h, h, h,-h,  h, h,-h, h, h,h,  h, h,h, -h, h,h,  -h, h,h, -h, h,-h,
      -h,-h,-h,-h, h,-h,  h,-h,-h, h, h,-h,  h,-h,h, h, h,h,  -h,-h,h,-h, h,h,
    ]);
    this.wireVbo = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, this.wireVbo);
    gl.bufferData(gl.ARRAY_BUFFER, wireVerts, gl.STATIC_DRAW);

    const stars = new Float32Array(this.starCount * 3);
    let seed = 42;
    const rand = () => {
      seed = (seed * 1664525 + 1013904223) >>> 0;
      return seed / 4294967296;
    };
    for (let i = 0; i < this.starCount; i++) {
      const theta = rand() * Math.PI * 2;
      const phi = rand() * Math.PI * 0.65;
      const r = 98;
      stars[i * 3] = r * Math.sin(phi) * Math.cos(theta);
      stars[i * 3 + 1] = r * Math.cos(phi) + 8;
      stars[i * 3 + 2] = r * Math.sin(phi) * Math.sin(theta);
    }
    this.starVbo = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, this.starVbo);
    gl.bufferData(gl.ARRAY_BUFFER, stars, gl.STATIC_DRAW);

    const stacks = 12;
    const slices = 20;
    const skyRadius = 115;
    const skyVerts: number[] = [];
    const skyIndices: number[] = [];
    for (let st = 0; st <= stacks; st++) {
      const phi = (st / stacks) * Math.PI;
      const y = Math.cos(phi) * skyRadius;
      const ringR = Math.sin(phi) * skyRadius;
      for (let sl = 0; sl <= slices; sl++) {
        const theta = (sl / slices) * 2 * Math.PI;
        skyVerts.push(Math.cos(theta) * ringR, y, Math.sin(theta) * ringR);
      }
    }
    for (let st = 0; st < stacks; st++) {
      for (let sl = 0; sl < slices; sl++) {
        const a = st * (slices + 1) + sl;
        const b = (st + 1) * (slices + 1) + sl;
        const c = (st + 1) * (slices + 1) + (sl + 1);
        const d = st * (slices + 1) + (sl + 1);
        skyIndices.push(a, b, c, a, c, d);
      }
    }
    this.skyIndexCount = skyIndices.length;
    this.skyVbo = gl.createBuffer();
    this.skyIbo = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, this.skyVbo);
    gl.bufferData(gl.ARRAY_BUFFER, new Float32Array(skyVerts), gl.STATIC_DRAW);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, this.skyIbo);
    gl.bufferData(gl.ELEMENT_ARRAY_BUFFER, new Uint16Array(skyIndices), gl.STATIC_DRAW);

    gl.bindBuffer(gl.ARRAY_BUFFER, null);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, null);
  }

  public clearChunks() {
    const gl = this.gl;
    for (const c of this.chunks.values()) {
      if (c.opaqueVbo) gl.deleteBuffer(c.opaqueVbo);
      if (c.opaqueIbo) gl.deleteBuffer(c.opaqueIbo);
      if (c.transVbo) gl.deleteBuffer(c.transVbo);
      if (c.transIbo) gl.deleteBuffer(c.transIbo);
    }
    this.chunks.clear();
  }

  private syncChunks(session: WebGameSession) {
    const gl = this.gl;
    const pid = session.getActivePlanetId();
    if (pid !== this.currentPlanetId) {
      this.clearChunks();
      this.currentPlanetId = pid;
    }

    const activeKeys = new Set(session.getActiveChunkKeys());
    for (const [k, gpu] of this.chunks.entries()) {
      if (!activeKeys.has(k)) {
        if (gpu.opaqueVbo) gl.deleteBuffer(gpu.opaqueVbo);
        if (gpu.opaqueIbo) gl.deleteBuffer(gpu.opaqueIbo);
        if (gpu.transVbo) gl.deleteBuffer(gpu.transVbo);
        if (gpu.transIbo) gl.deleteBuffer(gpu.transIbo);
        this.chunks.delete(k);
      }
    }

    const uploads = session.getViewportChunksToUpload(4);
    for (const m of uploads) {
      const key = `${m.chunkX}_${m.chunkZ}`;
      const existing = this.chunks.get(key);
      if (existing) {
        if (existing.opaqueVbo) gl.deleteBuffer(existing.opaqueVbo);
        if (existing.opaqueIbo) gl.deleteBuffer(existing.opaqueIbo);
        if (existing.transVbo) gl.deleteBuffer(existing.transVbo);
        if (existing.transIbo) gl.deleteBuffer(existing.transIbo);
      }

      const gpu: GpuChunk = {
        opaqueVbo: null,
        opaqueIbo: null,
        opaqueCount: m.opaqueIndexCount,
        transVbo: null,
        transIbo: null,
        transCount: m.transIndexCount,
      };
      if (m.opaqueIndexCount > 0) {
        gpu.opaqueVbo = gl.createBuffer();
        gl.bindBuffer(gl.ARRAY_BUFFER, gpu.opaqueVbo);
        gl.bufferData(gl.ARRAY_BUFFER, m.opaqueVerts, gl.STATIC_DRAW);

        gpu.opaqueIbo = gl.createBuffer();
        gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, gpu.opaqueIbo);
        gl.bufferData(
          gl.ELEMENT_ARRAY_BUFFER,
          new Uint16Array(m.opaqueIndices.buffer, m.opaqueIndices.byteOffset, m.opaqueIndexCount),
          gl.STATIC_DRAW
        );
      }
      if (m.transIndexCount > 0) {
        gpu.transVbo = gl.createBuffer();
        gl.bindBuffer(gl.ARRAY_BUFFER, gpu.transVbo);
        gl.bufferData(gl.ARRAY_BUFFER, m.transVerts, gl.STATIC_DRAW);

        gpu.transIbo = gl.createBuffer();
        gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, gpu.transIbo);
        gl.bufferData(
          gl.ELEMENT_ARRAY_BUFFER,
          new Uint16Array(m.transIndices.buffer, m.transIndices.byteOffset, m.transIndexCount),
          gl.STATIC_DRAW
        );
      }
      this.chunks.set(key, gpu);
    }
    gl.bindBuffer(gl.ARRAY_BUFFER, null);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, null);
  }

  public render(
    session: WebGameSession,
    atmos: AtmosphereState,
    dayTimeNormalized: number,
    miningProgress: number,
    width: number,
    height: number,
    ambientVisionBoost = 0,
    graphicsQuality: GraphicsQuality = 'MEDIUM'
  ) {
    const gl = this.gl;
    gl.viewport(0, 0, width, height);
    this.syncChunks(session);

    const vpMatrix = session.getVpMatrix();
    const projMatrix = session.getProjMatrix();
    const camPos = session.getCameraPos();
    const pid = session.getActivePlanetId();

    const qualityFogMul = graphicsQuality === 'LOW' ? 1.42 : graphicsQuality === 'HIGH' ? 0.72 : 1.0;
    const effFogDensity = atmos.fogDensity * qualityFogMul;
    const vBoost = Math.max(0, Math.min(0.45, ambientVisionBoost));
    const effAtmos: AtmosphereState = {
      ...atmos,
      fogDensity: effFogDensity,
      ambient: [
        Math.min(1.25, atmos.ambient[0] + vBoost),
        Math.min(1.25, atmos.ambient[1] + vBoost),
        Math.min(1.25, atmos.ambient[2] + vBoost),
      ],
    };

    gl.clearColor(effAtmos.fog[0], effAtmos.fog[1], effAtmos.fog[2], 1);
    gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT);

    // 1. Skybox + Stars + Celestial bodies
    this.renderSkyPass(vpMatrix, camPos, effAtmos, dayTimeNormalized, pid);

    // 2. Opaque Voxels
    this.renderTerrainPass(vpMatrix, camPos, effAtmos, false);

    // 3. Mobs, Bosses, Active Character, TNT, Projectiles, Particles
    this.renderEntitiesPass(session, vpMatrix, effAtmos);

    // 4. Translucent Water/Ice/Glass
    gl.enable(gl.BLEND);
    gl.blendFunc(gl.SRC_ALPHA, gl.ONE_MINUS_SRC_ALPHA);
    gl.depthMask(false);
    this.renderTerrainPass(vpMatrix, camPos, effAtmos, true);
    gl.depthMask(true);
    gl.disable(gl.BLEND);

    // 5. Target Wireframe + First Person Held Item
    this.renderTargetWireframe(session, vpMatrix, miningProgress);
    this.renderFirstPersonParts(session, projMatrix, effAtmos);
  }

  private renderSkyPass(
    vpMatrix: Float32Array,
    camPos: Float32Array,
    atmos: AtmosphereState,
    dayTimeNormalized: number,
    pid: string
  ) {
    const gl = this.gl;
    gl.disable(gl.DEPTH_TEST);
    gl.depthMask(false);
    gl.disable(gl.CULL_FACE);

    gl.useProgram(this.skyShader.program);
    const skyPosAttr = this.skyShader.attrib('aPos');
    gl.enableVertexAttribArray(skyPosAttr);
    mat4Identity(this.modelMatrix);
    mat4Translate(this.modelMatrix, camPos[0], camPos[1], camPos[2]);
    mat4Multiply(this.mvpMatrix, vpMatrix, this.modelMatrix);

    gl.uniformMatrix4fv(this.skyShader.uniform('uMvp'), false, this.mvpMatrix);
    gl.uniform3f(this.skyShader.uniform('uZenithColor'), atmos.skyTop[0], atmos.skyTop[1], atmos.skyTop[2]);
    gl.uniform3f(this.skyShader.uniform('uHorizonColor'), atmos.skyHorizon[0], atmos.skyHorizon[1], atmos.skyHorizon[2]);
    gl.uniform3f(this.skyShader.uniform('uGlowColor'), atmos.glow[0], atmos.glow[1], atmos.glow[2]);
    gl.uniform3f(this.skyShader.uniform('uSunDir'), atmos.sunDir[0], atmos.sunDir[1], atmos.sunDir[2]);
    gl.uniform1f(this.skyShader.uniform('uGlowStrength'), atmos.glowStrength);

    gl.bindBuffer(gl.ARRAY_BUFFER, this.skyVbo);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, this.skyIbo);
    gl.vertexAttribPointer(skyPosAttr, 3, gl.FLOAT, false, 12, 0);
    gl.drawElements(gl.TRIANGLES, this.skyIndexCount, gl.UNSIGNED_SHORT, 0);
    gl.disableVertexAttribArray(skyPosAttr);

    gl.enable(gl.CULL_FACE);

    if (atmos.starAlpha > 0.02) {
      gl.enable(gl.BLEND);
      gl.blendFunc(gl.SRC_ALPHA, gl.ONE_MINUS_SRC_ALPHA);
      gl.useProgram(this.flatShader.program);
      const posAttr = this.flatShader.attrib('aPos');
      gl.enableVertexAttribArray(posAttr);
      mat4Identity(this.modelMatrix);
      mat4Translate(this.modelMatrix, camPos[0], camPos[1], camPos[2]);
      mat4RotateAxis(this.modelMatrix, dayTimeNormalized * 360 * 0.4, 0.2, 1, 0.1);
      mat4Multiply(this.mvpMatrix, vpMatrix, this.modelMatrix);
      gl.uniformMatrix4fv(this.flatShader.uniform('uMvp'), false, this.mvpMatrix);
      gl.uniform4f(this.flatShader.uniform('uColor'), 0.9, 0.95, 1.0, atmos.starAlpha);
      gl.bindBuffer(gl.ARRAY_BUFFER, this.starVbo);
      gl.vertexAttribPointer(posAttr, 3, gl.FLOAT, false, 12, 0);
      gl.drawArrays(gl.POINTS, 0, this.starCount);
      gl.disableVertexAttribArray(posAttr);
      gl.disable(gl.BLEND);
    }

    // Orbiting Sun / Moon / Planets
    gl.useProgram(this.entityShader.program);
    const ePos = this.entityShader.attrib('aPos');
    const eNorm = this.entityShader.attrib('aNormal');
    const eUv = this.entityShader.attrib('aUv');
    gl.enableVertexAttribArray(ePos);
    gl.enableVertexAttribArray(eNorm);
    gl.enableVertexAttribArray(eUv);
    gl.bindBuffer(gl.ARRAY_BUFFER, this.cubeVbo);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, this.cubeIbo);
    gl.vertexAttribPointer(ePos, 3, gl.FLOAT, false, 32, 0);
    gl.vertexAttribPointer(eNorm, 3, gl.FLOAT, false, 32, 12);
    gl.vertexAttribPointer(eUv, 2, gl.FLOAT, false, 32, 24);
    gl.uniform3f(this.entityShader.uniform('uLightDir'), atmos.lightDir[0], atmos.lightDir[1], atmos.lightDir[2]);
    gl.uniform3f(this.entityShader.uniform('uAmbientLight'), atmos.ambient[0], atmos.ambient[1], atmos.ambient[2]);
    gl.uniform4f(this.entityShader.uniform('uTexRect'), 0, 0, 1, 1);
    gl.uniform1f(this.entityShader.uniform('uUseTexture'), 0);

    const sunAngle = dayTimeNormalized * 2 * Math.PI;
    const sx = camPos[0] + Math.cos(sunAngle) * 86;
    const sy = camPos[1] + Math.sin(sunAngle) * 76;
    const sz = camPos[2] - 32;
    if (sy > camPos[1] - 12) {
      const sunSize =
        pid === 'mercury'
          ? 18
          : pid === 'sun'
          ? 16
          : pid === 'venus'
          ? 9.5
          : pid === 'mars'
          ? 5.2
          : pid === 'jupiter'
          ? 3.8
          : pid === 'saturn'
          ? 3.2
          : pid === 'uranus'
          ? 2.6
          : pid === 'neptune'
          ? 2.2
          : 7.5;
      this.drawCube(vpMatrix, sx, sy, sz, sunSize, sunSize, sunSize, 0, atmos.sunColor[0], atmos.sunColor[1], atmos.sunColor[2], 1, true);
      if (pid === 'sun') {
        this.drawCube(vpMatrix, sx, sy, sz, 24, 24, 1.2, 0.35, 1, 0.56, 0.05, 1, true);
      }
    }
    if (pid === 'earth') {
      const mx = camPos[0] - Math.cos(sunAngle) * 86;
      const my = camPos[1] - Math.sin(sunAngle) * 76;
      if (my > camPos[1] - 12) this.drawCube(vpMatrix, mx, my, sz, 5.8, 5.8, 5.8, 0, 0.88, 0.92, 1.0, 1, true);
    } else if (pid === 'mars') {
      const mx = camPos[0] - Math.cos(sunAngle) * 84;
      const my = camPos[1] - Math.sin(sunAngle) * 72;
      if (my > camPos[1] - 12) {
        this.drawCube(vpMatrix, mx, my, sz, 3.6, 2.9, 3.2, 0.3, 0.78, 0.66, 0.58, 1, true);
        this.drawCube(vpMatrix, mx + 12, my + 7, sz - 8, 2.0, 1.8, 2.0, 0.6, 0.85, 0.76, 0.7, 1, true);
      }
    } else if (pid === 'moon') {
      const ex = camPos[0] - 52, ey = camPos[1] + 34, ez = camPos[2] - 48;
      this.drawCube(vpMatrix, ex, ey, ez, 9.5, 9.5, 9.5, 0.35, 0.16, 0.52, 0.95, 1, true);
      this.drawCube(vpMatrix, ex + 1.4, ey + 1.2, ez + 1.4, 6.2, 5.4, 6.2, 0.35, 0.3, 0.78, 0.36, 1, true);
    } else if (pid === 'mercury') {
      const fx = camPos[0] + 46, fy = camPos[1] + 40, fz = camPos[2] - 54;
      this.drawCube(vpMatrix, fx, fy, fz, 13, 13, 13, 0.25, 1.0, 0.65, 0.2, 1, true);
    } else if (pid === 'venus') {
      const vx = camPos[0] - 50, vy = camPos[1] + 36, vz = camPos[2] - 48;
      this.drawCube(vpMatrix, vx, vy, vz, 8.2, 8.2, 8.2, 0.2, 0.96, 0.78, 0.34, 1, true);
    } else if (pid === 'jupiter') {
      const jx = camPos[0] - 50, jy = camPos[1] + 38, jz = camPos[2] - 52;
      this.drawCube(vpMatrix, jx, jy, jz, 12.5, 11.2, 12.5, 0.18, 0.88, 0.56, 0.34, 1, true);
      this.drawCube(vpMatrix, jx, jy - 2.2, jz, 12.8, 2.4, 12.8, 0.18, 0.78, 0.26, 0.16, 1, true);
      this.drawCube(vpMatrix, jx + 15, jy + 5, jz + 4, 2.2, 2.2, 2.2, 0, 0.95, 0.88, 0.5, 1, true);
    } else if (pid === 'saturn') {
      const ax = camPos[0] - 52, ay = camPos[1] + 38, az = camPos[2] - 50;
      this.drawCube(vpMatrix, ax, ay, az, 9.2, 8.6, 9.2, 0.35, 0.94, 0.82, 0.48, 1, true);
      this.drawCube(vpMatrix, ax, ay, az, 21, 0.7, 21, 0.35, 0.98, 0.9, 0.65, 0.95, true);
    } else if (pid === 'uranus') {
      const ux = camPos[0] - 50, uy = camPos[1] + 36, uz = camPos[2] - 48;
      this.drawCube(vpMatrix, ux, uy, uz, 8.0, 8.0, 8.0, 0.2, 0.4, 0.9, 0.96, 1, true);
      this.drawCube(vpMatrix, ux, uy, uz, 1.0, 16, 16, 0.2, 0.75, 0.98, 1.0, 0.9, true);
    } else if (pid === 'neptune') {
      const nx = camPos[0] - 52, ny = camPos[1] + 38, nz = camPos[2] - 50;
      this.drawCube(vpMatrix, nx, ny, nz, 8.4, 8.4, 8.4, 0.25, 0.18, 0.42, 0.98, 1, true);
      this.drawCube(vpMatrix, nx + 13, ny + 6, nz + 3, 2.4, 2.4, 2.4, 0, 0.76, 0.92, 1.0, 1, true);
    } else {
      const rx = camPos[0] - 54, ry = camPos[1] + 40, rz = camPos[2] - 48;
      this.drawCube(vpMatrix, rx, ry, rz, 6.5, 6.5, 6.5, 0.4, 0.78, 0.25, 0.96, 1, true);
      this.drawCube(vpMatrix, rx, ry, rz, 14, 0.5, 14, 0.4, 0, 0.92, 1, 1, true);
    }

    gl.disableVertexAttribArray(ePos);
    gl.disableVertexAttribArray(eNorm);
    gl.disableVertexAttribArray(eUv);
    gl.depthMask(true);
    gl.enable(gl.DEPTH_TEST);
  }

  private renderTerrainPass(vpMatrix: Float32Array, camPos: Float32Array, atmos: AtmosphereState, translucent: boolean) {
    const gl = this.gl;
    gl.useProgram(this.worldShader.program);
    gl.uniformMatrix4fv(this.worldShader.uniform('uMvp'), false, vpMatrix);
    gl.uniform3f(this.worldShader.uniform('uViewPos'), camPos[0], camPos[1], camPos[2]);
    gl.uniform3f(this.worldShader.uniform('uFogColor'), atmos.fog[0], atmos.fog[1], atmos.fog[2]);
    gl.uniform1f(this.worldShader.uniform('uFogDensity'), atmos.fogDensity);
    gl.uniform3f(this.worldShader.uniform('uAmbientLight'), atmos.ambient[0], atmos.ambient[1], atmos.ambient[2]);

    gl.activeTexture(gl.TEXTURE0);
    gl.bindTexture(gl.TEXTURE_2D, this.blockAtlasTex);
    gl.uniform1i(this.worldShader.uniform('uTexture'), 0);

    const posAttr = this.worldShader.attrib('aPos');
    const uvAttr = this.worldShader.attrib('aUv');
    const colAttr = this.worldShader.attrib('aColor');
    gl.enableVertexAttribArray(posAttr);
    gl.enableVertexAttribArray(uvAttr);
    gl.enableVertexAttribArray(colAttr);

    const stride = 9 * 4;
    for (const chunk of this.chunks.values()) {
      const vbo = translucent ? chunk.transVbo : chunk.opaqueVbo;
      const ibo = translucent ? chunk.transIbo : chunk.opaqueIbo;
      const count = translucent ? chunk.transCount : chunk.opaqueCount;
      if (!vbo || !ibo || count <= 0) continue;

      gl.bindBuffer(gl.ARRAY_BUFFER, vbo);
      gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, ibo);
      gl.vertexAttribPointer(posAttr, 3, gl.FLOAT, false, stride, 0);
      gl.vertexAttribPointer(uvAttr, 2, gl.FLOAT, false, stride, 12);
      gl.vertexAttribPointer(colAttr, 4, gl.FLOAT, false, stride, 20);
      gl.drawElements(gl.TRIANGLES, count, gl.UNSIGNED_SHORT, 0);
    }

    gl.disableVertexAttribArray(posAttr);
    gl.disableVertexAttribArray(uvAttr);
    gl.disableVertexAttribArray(colAttr);
  }

  private renderEntitiesPass(session: WebGameSession, vpMatrix: Float32Array, atmos: AtmosphereState) {
    const gl = this.gl;
    const data = session.getEntityCubesBuffer();
    if (data.length === 0) return;

    gl.useProgram(this.entityShader.program);
    gl.activeTexture(gl.TEXTURE0);
    gl.bindTexture(gl.TEXTURE_2D, this.mobAtlasTex);
    gl.uniform1i(this.entityShader.uniform('uTexture'), 0);

    const posAttr = this.entityShader.attrib('aPos');
    const normAttr = this.entityShader.attrib('aNormal');
    const uvAttr = this.entityShader.attrib('aUv');
    gl.enableVertexAttribArray(posAttr);
    gl.enableVertexAttribArray(normAttr);
    gl.enableVertexAttribArray(uvAttr);
    gl.bindBuffer(gl.ARRAY_BUFFER, this.cubeVbo);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, this.cubeIbo);
    gl.vertexAttribPointer(posAttr, 3, gl.FLOAT, false, 32, 0);
    gl.vertexAttribPointer(normAttr, 3, gl.FLOAT, false, 32, 12);
    gl.vertexAttribPointer(uvAttr, 2, gl.FLOAT, false, 32, 24);
    gl.uniform3f(this.entityShader.uniform('uLightDir'), atmos.lightDir[0], atmos.lightDir[1], atmos.lightDir[2]);
    gl.uniform3f(this.entityShader.uniform('uAmbientLight'), atmos.ambient[0], atmos.ambient[1], atmos.ambient[2]);

    for (let i = 0; i + 19 < data.length; i += 20) {
      const textured = data[i] > 0.5;
      const x = data[i + 1], y = data[i + 2], z = data[i + 3];
      const sx = data[i + 4], sy = data[i + 5], sz = data[i + 6];
      const yawRad = data[i + 7];
      const r = data[i + 8], g = data[i + 9], b = data[i + 10];
      const unlit = data[i + 11] > 0.5;

      mat4Identity(this.modelMatrix);
      mat4Translate(this.modelMatrix, x, y, z);
      if (yawRad !== 0) {
        mat4RotateAxis(this.modelMatrix, (-yawRad * 180) / Math.PI, 0, 1, 0);
      }
      mat4Scale(this.modelMatrix, sx, sy, sz);
      mat4Multiply(this.mvpMatrix, vpMatrix, this.modelMatrix);

      gl.uniformMatrix4fv(this.entityShader.uniform('uMvp'), false, this.mvpMatrix);
      gl.uniformMatrix4fv(this.entityShader.uniform('uModel'), false, this.modelMatrix);
      gl.uniform4f(this.entityShader.uniform('uColor'), r, g, b, 1);
      gl.uniform1f(this.entityShader.uniform('uUnlit'), unlit ? 1 : 0);

      if (!textured) {
        gl.uniform1f(this.entityShader.uniform('uUseTexture'), 0);
        gl.uniform4f(this.entityShader.uniform('uTexRect'), 0, 0, 1, 1);
        gl.drawElements(gl.TRIANGLES, 36, gl.UNSIGNED_SHORT, 0);
      } else {
        gl.uniform1f(this.entityShader.uniform('uUseTexture'), 1);
        const bu0 = data[i + 12], bv0 = data[i + 13], bu1 = data[i + 14], bv1 = data[i + 15];
        const fu0 = data[i + 16], fv0 = data[i + 17], fu1 = data[i + 18], fv1 = data[i + 19];
        if (Math.abs(bu0 - fu0) < 1e-4 && Math.abs(bv0 - fv0) < 1e-4) {
          gl.uniform4f(this.entityShader.uniform('uTexRect'), bu0, bv0, bu1 - bu0, bv1 - bv0);
          gl.drawElements(gl.TRIANGLES, 36, gl.UNSIGNED_SHORT, 0);
        } else {
          gl.uniform4f(this.entityShader.uniform('uTexRect'), fu0, fv0, fu1 - fu0, fv1 - fv0);
          gl.drawElements(gl.TRIANGLES, 6, gl.UNSIGNED_SHORT, 12);
          gl.uniform4f(this.entityShader.uniform('uTexRect'), bu0, bv0, bu1 - bu0, bv1 - bv0);
          gl.drawElements(gl.TRIANGLES, 6, gl.UNSIGNED_SHORT, 0);
          gl.drawElements(gl.TRIANGLES, 24, gl.UNSIGNED_SHORT, 24);
        }
      }
    }

    const throwData = session.getThrowablePartsBuffer();
    if (throwData.length > 0) {
      gl.uniform1f(this.entityShader.uniform('uUseTexture'), 0);
      gl.uniform4f(this.entityShader.uniform('uTexRect'), 0, 0, 1, 1);
      for (let i = 0; i + 15 < throwData.length; i += 16) {
        const wx = throwData[i], wy = throwData[i + 1], wz = throwData[i + 2];
        const rxDeg = throwData[i + 3], ryDeg = throwData[i + 4], rzDeg = throwData[i + 5];
        const lx = throwData[i + 6], ly = throwData[i + 7], lz = throwData[i + 8];
        const sx = throwData[i + 9], sy = throwData[i + 10], sz = throwData[i + 11];
        const r = throwData[i + 12], g = throwData[i + 13], b = throwData[i + 14];
        const unlit = throwData[i + 15] > 0.5;

        mat4Identity(this.modelMatrix);
        mat4Translate(this.modelMatrix, wx, wy, wz);
        if (ryDeg !== 0) mat4RotateAxis(this.modelMatrix, ryDeg, 0, 1, 0);
        if (rxDeg !== 0) mat4RotateAxis(this.modelMatrix, rxDeg, 1, 0, 0);
        if (rzDeg !== 0) mat4RotateAxis(this.modelMatrix, rzDeg, 0, 0, 1);
        if (lx !== 0 || ly !== 0 || lz !== 0) mat4Translate(this.modelMatrix, lx, ly, lz);
        mat4Scale(this.modelMatrix, sx, sy, sz);
        mat4Multiply(this.mvpMatrix, vpMatrix, this.modelMatrix);

        gl.uniformMatrix4fv(this.entityShader.uniform('uMvp'), false, this.mvpMatrix);
        gl.uniformMatrix4fv(this.entityShader.uniform('uModel'), false, this.modelMatrix);
        gl.uniform4f(this.entityShader.uniform('uColor'), r, g, b, 1);
        gl.uniform1f(this.entityShader.uniform('uUnlit'), unlit ? 1 : 0);
        gl.drawElements(gl.TRIANGLES, 36, gl.UNSIGNED_SHORT, 0);
      }
    }

    gl.disableVertexAttribArray(posAttr);
    gl.disableVertexAttribArray(normAttr);
    gl.disableVertexAttribArray(uvAttr);
  }

  private renderTargetWireframe(session: WebGameSession, vpMatrix: Float32Array, miningProgress: number) {
    const coords = session.getTargetBlockCoords();
    if (coords.length < 3) return;
    const gl = this.gl;
    gl.useProgram(this.flatShader.program);
    const posAttr = this.flatShader.attrib('aPos');
    gl.enableVertexAttribArray(posAttr);

    mat4Identity(this.modelMatrix);
    mat4Translate(this.modelMatrix, coords[0] + 0.5, coords[1] + 0.5, coords[2] + 0.5);
    mat4Scale(this.modelMatrix, 1.015, 1.015, 1.015);
    mat4Multiply(this.mvpMatrix, vpMatrix, this.modelMatrix);
    gl.uniformMatrix4fv(this.flatShader.uniform('uMvp'), false, this.mvpMatrix);
    gl.uniform4f(this.flatShader.uniform('uColor'), 0.15, 0.15, 0.15, miningProgress > 0 ? 1.0 : 0.65);

    gl.bindBuffer(gl.ARRAY_BUFFER, this.wireVbo);
    gl.vertexAttribPointer(posAttr, 3, gl.FLOAT, false, 12, 0);
    gl.drawArrays(gl.LINES, 0, 24);
    gl.disableVertexAttribArray(posAttr);
  }

  private renderFirstPersonParts(session: WebGameSession, projMatrix: Float32Array, atmos: AtmosphereState) {
    const parts = session.getFirstPersonPartsBuffer();
    if (parts.length === 0) return;
    const gl = this.gl;
    gl.clear(gl.DEPTH_BUFFER_BIT);
    gl.useProgram(this.entityShader.program);
    const posAttr = this.entityShader.attrib('aPos');
    const normAttr = this.entityShader.attrib('aNormal');
    const uvAttr = this.entityShader.attrib('aUv');
    gl.enableVertexAttribArray(posAttr);
    gl.enableVertexAttribArray(normAttr);
    gl.enableVertexAttribArray(uvAttr);
    gl.bindBuffer(gl.ARRAY_BUFFER, this.cubeVbo);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, this.cubeIbo);
    gl.vertexAttribPointer(posAttr, 3, gl.FLOAT, false, 32, 0);
    gl.vertexAttribPointer(normAttr, 3, gl.FLOAT, false, 32, 12);
    gl.vertexAttribPointer(uvAttr, 2, gl.FLOAT, false, 32, 24);
    gl.uniform3f(this.entityShader.uniform('uLightDir'), 0.4, 0.8, 0.5);
    gl.uniform3f(
      this.entityShader.uniform('uAmbientLight'),
      Math.max(0.55, atmos.ambient[0]),
      Math.max(0.57, atmos.ambient[1]),
      Math.max(0.62, atmos.ambient[2])
    );
    gl.uniform1i(this.entityShader.uniform('uTexture'), 0);
    gl.uniform1f(this.entityShader.uniform('uUnlit'), 0);

    for (let i = 0; i + 19 < parts.length; i += 20) {
      const texMode = parts[i];
      mat4Identity(this.modelMatrix);
      mat4Translate(this.modelMatrix, parts[i + 1], parts[i + 2], parts[i + 3]);
      mat4RotateAxis(this.modelMatrix, parts[i + 8], 0, 1, 0);
      mat4RotateAxis(this.modelMatrix, parts[i + 7], 1, 0, 0);
      mat4Scale(this.modelMatrix, parts[i + 4], parts[i + 5], parts[i + 6]);
      mat4Multiply(this.mvpMatrix, projMatrix, this.modelMatrix);
      gl.uniformMatrix4fv(this.entityShader.uniform('uMvp'), false, this.mvpMatrix);
      gl.uniformMatrix4fv(this.entityShader.uniform('uModel'), false, this.modelMatrix);
      gl.uniform4f(this.entityShader.uniform('uColor'), parts[i + 9], parts[i + 10], parts[i + 11], 1);

      if (texMode < 0.5) {
        gl.uniform1f(this.entityShader.uniform('uUseTexture'), 0);
        gl.uniform4f(this.entityShader.uniform('uTexRect'), 0, 0, 1, 1);
        gl.drawElements(gl.TRIANGLES, 36, gl.UNSIGNED_SHORT, 0);
      } else if (texMode < 1.5) {
        gl.activeTexture(gl.TEXTURE0);
        gl.bindTexture(gl.TEXTURE_2D, this.blockAtlasTex);
        gl.uniform1f(this.entityShader.uniform('uUseTexture'), 1);
        const tu0 = parts[i + 12], tv0 = parts[i + 13], tu1 = parts[i + 14], tv1 = parts[i + 15];
        const su0 = parts[i + 16], sv0 = parts[i + 17], su1 = parts[i + 18], sv1 = parts[i + 19];
        gl.uniform4f(this.entityShader.uniform('uTexRect'), su0, sv0, su1 - su0, sv1 - sv0);
        gl.drawElements(gl.TRIANGLES, 24, gl.UNSIGNED_SHORT, 0);
        gl.uniform4f(this.entityShader.uniform('uTexRect'), tu0, tv0, tu1 - tu0, tv1 - tv0);
        gl.drawElements(gl.TRIANGLES, 12, gl.UNSIGNED_SHORT, 48);
      } else {
        gl.activeTexture(gl.TEXTURE0);
        gl.bindTexture(gl.TEXTURE_2D, this.itemAtlasTex);
        gl.uniform1f(this.entityShader.uniform('uUseTexture'), 1);
        const tu0 = parts[i + 12], tv0 = parts[i + 13], tu1 = parts[i + 14], tv1 = parts[i + 15];
        gl.uniform4f(this.entityShader.uniform('uTexRect'), tu0, tv0, tu1 - tu0, tv1 - tv0);
        gl.drawElements(gl.TRIANGLES, 36, gl.UNSIGNED_SHORT, 0);
      }
    }

    gl.disableVertexAttribArray(posAttr);
    gl.disableVertexAttribArray(normAttr);
    gl.disableVertexAttribArray(uvAttr);
  }

  private drawCube(
    vpMatrix: Float32Array,
    x: number, y: number, z: number,
    sx: number, sy: number, sz: number,
    yawRad: number,
    r: number, g: number, b: number, a: number,
    unlit: boolean
  ) {
    const gl = this.gl;
    mat4Identity(this.modelMatrix);
    mat4Translate(this.modelMatrix, x, y, z);
    if (yawRad !== 0) {
      mat4RotateAxis(this.modelMatrix, (-yawRad * 180) / Math.PI, 0, 1, 0);
    }
    mat4Scale(this.modelMatrix, sx, sy, sz);
    mat4Multiply(this.mvpMatrix, vpMatrix, this.modelMatrix);
    gl.uniformMatrix4fv(this.entityShader.uniform('uMvp'), false, this.mvpMatrix);
    gl.uniformMatrix4fv(this.entityShader.uniform('uModel'), false, this.modelMatrix);
    gl.uniform4f(this.entityShader.uniform('uColor'), r, g, b, a);
    gl.uniform1f(this.entityShader.uniform('uUnlit'), unlit ? 1 : 0);
    gl.drawElements(gl.TRIANGLES, 36, gl.UNSIGNED_SHORT, 0);
  }

  public dispose() {
    this.clearChunks();
    const gl = this.gl;
    if (this.blockAtlasTex) gl.deleteTexture(this.blockAtlasTex);
    if (this.itemAtlasTex) gl.deleteTexture(this.itemAtlasTex);
    if (this.mobAtlasTex) gl.deleteTexture(this.mobAtlasTex);
    if (this.cubeVbo) gl.deleteBuffer(this.cubeVbo);
    if (this.cubeIbo) gl.deleteBuffer(this.cubeIbo);
    if (this.wireVbo) gl.deleteBuffer(this.wireVbo);
    if (this.starVbo) gl.deleteBuffer(this.starVbo);
    if (this.skyVbo) gl.deleteBuffer(this.skyVbo);
    if (this.skyIbo) gl.deleteBuffer(this.skyIbo);
  }
}
