
import { onRequest } from "../web/functions/api/[[route]]";

interface Env {
  DB: D1Database;
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    return onRequest({
      request,
      env,
    } as Parameters<typeof onRequest>[0]);
  },
};
