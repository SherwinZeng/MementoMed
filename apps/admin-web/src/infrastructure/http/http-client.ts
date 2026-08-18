import type { SerializableQuery } from '@/core/types/type-toolkit';

export interface RuntimeDecoder<Value> {
  parse(input: unknown): Value;
}

export interface HttpClient {
  get<Response, Query extends object>(
    path: string,
    query: SerializableQuery<Query>,
    decoder: RuntimeDecoder<Response>,
  ): Promise<Response>;

  post<Response, Body extends object>(
    path: string,
    body: Body,
    decoder: RuntimeDecoder<Response>,
  ): Promise<Response>;

  put<Response, Body extends object>(
    path: string,
    body: Body,
    decoder: RuntimeDecoder<Response>,
  ): Promise<Response>;

  delete<Response>(
    path: string,
    decoder: RuntimeDecoder<Response>,
  ): Promise<Response>;
}
