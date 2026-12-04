import type { ExecutionContext, Request as CfRequest, Response as CfResponse } from '@cloudflare/workers-types';
import { handleApiRequest, type Env } from '../functions/api/[[route]]';

export default {
  async fetch(request: CfRequest, env: Env, _ctx: ExecutionContext): Promise<CfResponse> {
    return handleApiRequest(request, env);
  },
};
