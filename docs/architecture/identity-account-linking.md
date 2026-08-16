# Identity Account Linking

Author: Sherwin Zeng <zengxiangruiit@gmail.com>

## Invariant

`identity_user` is the only Memento Med account. Phone, Alipay, WeChat, Apple, and QQ records are
verified login identities attached to that account. A social provider must never create a local user
before the first phone verification succeeds.

## First Social Login

1. The identity service exchanges the OAuth authorization code with the provider.
2. An existing active provider binding logs in its canonical user when that user has a verified phone.
3. A new provider identity produces a random five-minute `bindingTicket` stored in Redis by digest.
4. The client requests an SMS with purpose `BIND_PHONE`; the backend selects template `100004`.
5. The client submits the ticket, phone number, and SMS code to `/api/v1/identity/auth/phone/social-binding`.
6. The service resolves an existing phone account or creates one new `identity_user`.
7. The phone credential and provider identity are attached to the same `user_id` in one transaction.
8. Memento Med access and refresh tokens are issued only after the transaction succeeds.

During local mobile integration, `/api/v1/identity/auth/dev-social-login` creates stable simulated
Apple, WeChat, and Alipay identities. It skips only the provider SDK exchange; phone verification,
credential persistence, canonical user resolution, and token issuance remain identical to the
production flow. The direct `/dev-login` endpoint remains an isolated backend development tool and
must not be used by provider buttons.

## SMS Template Selection

| Purpose | Template | Usage |
| --- | --- | --- |
| `LOGIN` | `100001` | Normal phone verification login |
| `BIND_PHONE` | `100004` | First social login and binding a new phone |
| `VERIFY_BOUND_PHONE` | `100005` | Authenticated verification of an existing bound phone |

Verification codes use purpose-specific Redis contexts. A normal login code cannot complete a social
binding operation.

## Avatar Ownership

Provider profile URLs are import sources only. After canonical account creation, the backend downloads
the image through the SSRF-protected fetcher, validates the image signature and size, and stores it in
the existing avatar lifecycle on Aliyun OSS. `identity_user.avatar_url` contains the Memento Med OSS URL.
Provider login never overwrites an existing platform-managed or user-uploaded avatar.

Avatar import failure does not roll back a successful login. The user retains the default avatar and can
upload one later.

## Database Constraints

Phone and social binding tables use a generated nullable `active_marker`. Unique indexes apply only to
active rows, while historical unbound rows can remain for audit and account recovery.

- One active phone number belongs to one user.
- One user owns at most one active phone number.
- One active provider identity belongs to one user.
- One user owns at most one active identity for each provider and environment.

Legacy cases where an existing social identity and phone identity already belong to different users
return `ACCOUNT_MERGE_REQUIRED`. They must use the explicit account merge workflow rather than silently
moving medical learning data.
