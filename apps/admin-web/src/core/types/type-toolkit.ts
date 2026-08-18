/**
 * Provides compile-time constraints shared across administration bounded contexts.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */

declare const brandSymbol: unique symbol;

export type Brand<Value, Name extends string> = Value & {
  readonly [brandSymbol]: Name;
};

type AtomicValue = string | number | boolean | bigint | symbol | null | undefined;

export type DeepReadonly<Value> = Value extends AtomicValue | Date | Function
  ? Value
  : Value extends readonly (infer Item)[]
    ? readonly DeepReadonly<Item>[]
    : Value extends object
      ? { readonly [Key in keyof Value]: DeepReadonly<Value[Key]> }
      : Value;

export type KeysMatching<Shape, Constraint> = {
  [Key in keyof Shape]-?: Shape[Key] extends Constraint ? Key : never;
}[keyof Shape];

export type RequireAtLeastOne<Shape, Keys extends keyof Shape = keyof Shape> =
  Omit<Shape, Keys> &
    {
      [Key in Keys]-?: Required<Pick<Shape, Key>> &
        Partial<Pick<Shape, Exclude<Keys, Key>>>;
    }[Keys];

export type OptionalKeys<Shape extends object> = {
  [Key in keyof Shape]-?: object extends Pick<Shape, Key> ? Key : never;
}[keyof Shape];

export type RequiredKeys<Shape extends object> = Exclude<
  keyof Shape,
  OptionalKeys<Shape>
>;

export type SerializableQuery<Shape extends object> = {
  readonly [Key in RequiredKeys<Shape>]: Extract<
    Shape[Key],
    string | number | boolean
  >;
} & {
  readonly [Key in OptionalKeys<Shape>]?: Extract<
    Shape[Key],
    string | number | boolean | undefined
  >;
};

export function unsafeBrand<Value, Name extends string>(
  value: Value,
): Brand<Value, Name> {
  return value as Brand<Value, Name>;
}
