import React, { useEffect, useRef, useState } from 'react';
import { RotateCw } from 'lucide-react';
import { getCharacterPreviewParts, getMobAtlasData } from '../bridge/sharedBridge';
import type { CharacterDef } from '../types/cosmo';

export type PreviewAnimMode = 'IDLE' | 'WALK' | 'RUN' | 'JUMP' | 'INTERACT';

interface CharacterPreview3DProps {
  character: CharacterDef;
  animMode?: PreviewAnimMode;
  customEncoded?: string;
  className?: string;
}

const PREVIEW_VS = `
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

const PREVIEW_FS = `
  precision mediump float;
  uniform sampler2D uTexture;
  uniform vec4 uColor;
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
    float diff = max(dot(n, normalize(vec3(0.42, 0.78, 0.52))), 0.0);
    float shade = 0.52 + 0.48 * diff;
    gl_FragColor = vec4(base.rgb * shade, base.a);
  }
`;

function buildPerspective(fovDeg: number, aspect: number, near: number, far: number): Float32Array {
  const f = 1 / Math.tan((fovDeg * Math.PI) / 360);
  const nf = 1 / (near - far);
  const out = new Float32Array(16);
  out[0] = f / Math.max(0.1, aspect);
  out[5] = f;
  out[10] = (far + near) * nf;
  out[11] = -1;
  out[14] = 2 * far * near * nf;
  return out;
}

function buildLookAt(
  ex: number,
  ey: number,
  ez: number,
  cx: number,
  cy: number,
  cz: number
): Float32Array {
  let fx = cx - ex;
  let fy = cy - ey;
  let fz = cz - ez;
  const fLen = Math.hypot(fx, fy, fz) || 1;
  fx /= fLen;
  fy /= fLen;
  fz /= fLen;

  let sx = fy * 0 - fz * 1;
  let sy = fz * 0 - fx * 0;
  let sz = fx * 1 - fy * 0;
  // up = (0, 1, 0) => f x up = (-fz, 0, fx)
  sx = -fz;
  sy = 0;
  sz = fx;
  const sLen = Math.hypot(sx, sy, sz) || 1;
  sx /= sLen;
  sz /= sLen;

  const ux = sy * fz - sz * fy;
  const uy = sz * fx - sx * fz;
  const uz = sx * fy - sy * fx;

  const out = new Float32Array(16);
  out[0] = sx; out[4] = sy; out[8] = sz; out[12] = -(sx * ex + sy * ey + sz * ez);
  out[1] = ux; out[5] = uy; out[9] = uz; out[13] = -(ux * ex + uy * ey + uz * ez);
  out[2] = -fx; out[6] = -fy; out[10] = -fz; out[14] = fx * ex + fy * ey + fz * ez;
  out[3] = 0; out[7] = 0; out[11] = 0; out[15] = 1;
  return out;
}

function mulMat4(a: Float32Array, b: Float32Array): Float32Array {
  const out = new Float32Array(16);
  for (let col = 0; col < 4; col++) {
    const off = col * 4;
    for (let row = 0; row < 4; row++) {
      out[off + row] =
        a[row] * b[off] +
        a[row + 4] * b[off + 1] +
        a[row + 8] * b[off + 2] +
        a[row + 12] * b[off + 3];
    }
  }
  return out;
}

function buildPartModel(
  x: number,
  y: number,
  z: number,
  sx: number,
  sy: number,
  sz: number,
  yawRad: number
): Float32Array {
  const c = Math.cos(-yawRad);
  const s = Math.sin(-yawRad);
  const m = new Float32Array(16);
  // T * R_y * S
  m[0] = c * sx;
  m[1] = 0;
  m[2] = -s * sx;
  m[3] = 0;

  m[4] = 0;
  m[5] = sy;
  m[6] = 0;
  m[7] = 0;

  m[8] = s * sz;
  m[9] = 0;
  m[10] = c * sz;
  m[11] = 0;

  m[12] = x;
  m[13] = y;
  m[14] = z;
  m[15] = 1;
  return m;
}

export const CharacterPreview3D: React.FC<CharacterPreview3DProps> = ({
  character,
  animMode = 'IDLE',
  customEncoded = '',
  className = '',
}) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const yawRef = useRef<number>(0.42);
  const autoSpinRef = useRef<boolean>(true);
  const dragRef = useRef<{ active: boolean; lastX: number }>({ active: false, lastX: 0 });
  const characterIdRef = useRef<string>(character.id);
  const animModeRef = useRef<PreviewAnimMode>(animMode);
  const customEncodedRef = useRef<string>(customEncoded);
  const [fallbackMode, setFallbackMode] = useState(false);

  characterIdRef.current = character.id;
  animModeRef.current = animMode;
  customEncodedRef.current = customEncoded;

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const gl = canvas.getContext('webgl', { antialias: true, alpha: true }) ||
      (canvas.getContext('webgl2', { antialias: true, alpha: true }) as unknown as WebGLRenderingContext);
    if (!gl) {
      setFallbackMode(true);
      return;
    }

    const compile = (type: number, src: string) => {
      const s = gl.createShader(type);
      if (!s) throw new Error('shader fail');
      gl.shaderSource(s, src);
      gl.compileShader(s);
      if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) {
        throw new Error(gl.getShaderInfoLog(s) || 'shader error');
      }
      return s;
    };

    let program: WebGLProgram | null = null;
    try {
      const vs = compile(gl.VERTEX_SHADER, PREVIEW_VS);
      const fs = compile(gl.FRAGMENT_SHADER, PREVIEW_FS);
      program = gl.createProgram();
      if (!program) throw new Error('program fail');
      gl.attachShader(program, vs);
      gl.attachShader(program, fs);
      gl.linkProgram(program);
      if (!gl.getProgramParameter(program, gl.LINK_STATUS)) {
        throw new Error(gl.getProgramInfoLog(program) || 'link error');
      }
    } catch {
      setFallbackMode(true);
      return;
    }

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
    const vbo = gl.createBuffer();
    const ibo = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, vbo);
    gl.bufferData(gl.ARRAY_BUFFER, cubeData, gl.STATIC_DRAW);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, ibo);
    gl.bufferData(gl.ELEMENT_ARRAY_BUFFER, cubeIndices, gl.STATIC_DRAW);

    const atlas = getMobAtlasData();
    const tex = gl.createTexture();
    gl.bindTexture(gl.TEXTURE_2D, tex);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.NEAREST);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.NEAREST);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, atlas.size, atlas.size, 0, gl.RGBA, gl.UNSIGNED_BYTE, atlas.rgba);

    const aPos = gl.getAttribLocation(program, 'aPos');
    const aNorm = gl.getAttribLocation(program, 'aNormal');
    const aUv = gl.getAttribLocation(program, 'aUv');
    const uMvp = gl.getUniformLocation(program, 'uMvp');
    const uModel = gl.getUniformLocation(program, 'uModel');
    const uTexRect = gl.getUniformLocation(program, 'uTexRect');
    const uColor = gl.getUniformLocation(program, 'uColor');
    const uUnlit = gl.getUniformLocation(program, 'uUnlit');
    const uUseTexture = gl.getUniformLocation(program, 'uUseTexture');
    const uTexture = gl.getUniformLocation(program, 'uTexture');

    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const w = Math.max(160, Math.floor(canvas.clientWidth * dpr));
      const hPx = Math.max(180, Math.floor(canvas.clientHeight * dpr));
      if (canvas.width !== w || canvas.height !== hPx) {
        canvas.width = w;
        canvas.height = hPx;
      }
    };
    resize();
    const ro = new ResizeObserver(resize);
    ro.observe(canvas);

    let rafId = 0;
    const startMs = performance.now();
    let prevMs = startMs;

    const renderFrame = (now: number) => {
      const dt = Math.min(0.05, Math.max(0.001, (now - prevMs) / 1000));
      prevMs = now;
      if (autoSpinRef.current && !dragRef.current.active) {
        yawRef.current += dt * 0.72;
      }

      gl.viewport(0, 0, canvas.width, canvas.height);
      gl.clearColor(0.04, 0.06, 0.14, 1.0);
      gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT);
      gl.enable(gl.DEPTH_TEST);
      gl.enable(gl.CULL_FACE);

      const proj = buildPerspective(40, canvas.width / Math.max(1, canvas.height), 0.1, 30);
      const view = buildLookAt(0, 1.18, 3.35, 0, 0.98, 0);
      const vp = mulMat4(proj, view);

      gl.useProgram(program);
      gl.activeTexture(gl.TEXTURE0);
      gl.bindTexture(gl.TEXTURE_2D, tex);
      gl.uniform1i(uTexture, 0);

      gl.bindBuffer(gl.ARRAY_BUFFER, vbo);
      gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, ibo);
      gl.enableVertexAttribArray(aPos);
      gl.enableVertexAttribArray(aNorm);
      gl.enableVertexAttribArray(aUv);
      gl.vertexAttribPointer(aPos, 3, gl.FLOAT, false, 32, 0);
      gl.vertexAttribPointer(aNorm, 3, gl.FLOAT, false, 32, 12);
      gl.vertexAttribPointer(aUv, 2, gl.FLOAT, false, 32, 24);

      // Draw circular stage pedestal cube underneath character feet
      const stageM = buildPartModel(0, -0.09, 0, 1.45, 0.14, 1.45, yawRef.current * 0.2);
      gl.uniformMatrix4fv(uMvp, false, mulMat4(vp, stageM));
      gl.uniformMatrix4fv(uModel, false, stageM);
      gl.uniform4f(uColor, 0.14, 0.21, 0.36, 1.0);
      gl.uniform1f(uUnlit, 0);
      gl.uniform1f(uUseTexture, 0);
      gl.uniform4f(uTexRect, 0, 0, 1, 1);
      gl.drawElements(gl.TRIANGLES, 36, gl.UNSIGNED_SHORT, 0);

      const tSec = (now - startMs) / 1000;
      const parts = getCharacterPreviewParts(
        characterIdRef.current,
        tSec,
        animModeRef.current,
        yawRef.current,
        customEncodedRef.current
      );

      for (let i = 0; i + 19 < parts.length; i += 20) {
        const textured = parts[i] > 0.5;
        const model = buildPartModel(
          parts[i + 1],
          parts[i + 2],
          parts[i + 3],
          parts[i + 4],
          parts[i + 5],
          parts[i + 6],
          parts[i + 7]
        );
        gl.uniformMatrix4fv(uMvp, false, mulMat4(vp, model));
        gl.uniformMatrix4fv(uModel, false, model);
        gl.uniform4f(uColor, parts[i + 8], parts[i + 9], parts[i + 10], 1);
        gl.uniform1f(uUnlit, parts[i + 11] > 0.5 ? 1 : 0);

        if (!textured) {
          gl.uniform1f(uUseTexture, 0);
          gl.uniform4f(uTexRect, 0, 0, 1, 1);
          gl.drawElements(gl.TRIANGLES, 36, gl.UNSIGNED_SHORT, 0);
        } else {
          gl.uniform1f(uUseTexture, 1);
          const bu0 = parts[i + 12];
          const bv0 = parts[i + 13];
          const bu1 = parts[i + 14];
          const bv1 = parts[i + 15];
          const fu0 = parts[i + 16];
          const fv0 = parts[i + 17];
          const fu1 = parts[i + 18];
          const fv1 = parts[i + 19];
          if (Math.abs(bu0 - fu0) < 1e-4 && Math.abs(bv0 - fv0) < 1e-4) {
            gl.uniform4f(uTexRect, bu0, bv0, bu1 - bu0, bv1 - bv0);
            gl.drawElements(gl.TRIANGLES, 36, gl.UNSIGNED_SHORT, 0);
          } else {
            gl.uniform4f(uTexRect, fu0, fv0, fu1 - fu0, fv1 - fv0);
            gl.drawElements(gl.TRIANGLES, 6, gl.UNSIGNED_SHORT, 12);
            gl.uniform4f(uTexRect, bu0, bv0, bu1 - bu0, bv1 - bv0);
            gl.drawElements(gl.TRIANGLES, 6, gl.UNSIGNED_SHORT, 0);
            gl.drawElements(gl.TRIANGLES, 24, gl.UNSIGNED_SHORT, 24);
          }
        }
      }

      rafId = requestAnimationFrame(renderFrame);
    };
    rafId = requestAnimationFrame(renderFrame);

    return () => {
      cancelAnimationFrame(rafId);
      ro.disconnect();
      if (vbo) gl.deleteBuffer(vbo);
      if (ibo) gl.deleteBuffer(ibo);
      if (tex) gl.deleteTexture(tex);
      if (program) gl.deleteProgram(program);
    };
  }, []);

  if (fallbackMode) {
    return (
      <div
        className={`flex flex-col items-center justify-center rounded-xl border border-[#24325C] bg-[#090f24] p-4 ${className}`}
      >
        <div
          className="h-24 w-24 rounded-xl border-2 shadow-lg"
          style={{
            background: `linear-gradient(135deg, ${character.primaryHex}, ${character.secondaryHex})`,
            borderColor: character.accentHex,
          }}
        />
        <p className="mt-2 text-xs font-bold text-slate-300">{character.name}</p>
      </div>
    );
  }

  return (
    <div className={`relative overflow-hidden rounded-xl border border-[#24325C] bg-[#090f24] ${className}`}>
      <canvas
        ref={canvasRef}
        onPointerDown={(e) => {
          autoSpinRef.current = false;
          dragRef.current = { active: true, lastX: e.clientX };
          e.currentTarget.setPointerCapture(e.pointerId);
        }}
        onPointerMove={(e) => {
          if (!dragRef.current.active) return;
          const dx = e.clientX - dragRef.current.lastX;
          dragRef.current.lastX = e.clientX;
          yawRef.current += dx * 0.015;
        }}
        onPointerUp={() => {
          dragRef.current.active = false;
        }}
        onPointerCancel={() => {
          dragRef.current.active = false;
        }}
        className="block h-full w-full cursor-grab touch-none active:cursor-grabbing"
      />
      <button
        type="button"
        onClick={() => {
          autoSpinRef.current = !autoSpinRef.current;
        }}
        title="Toggle Auto-Rotate"
        className="absolute right-2 bottom-2 flex h-8 items-center gap-1 rounded-lg border border-white/20 bg-black/55 px-2 text-[10px] font-bold text-slate-200 hover:border-cyan-400"
      >
        <RotateCw className="h-3 w-3 text-cyan-400" />
        Drag 3D
      </button>
    </div>
  );
};
