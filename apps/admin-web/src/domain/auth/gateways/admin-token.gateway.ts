export interface AdminTokenCredentials {
  readonly identityCredential: string;
  readonly passphrase: string;
  readonly deviceId: string;
  readonly deviceName: string;
}

export interface IssuedAdminToken {
  readonly accessToken: string;
}

/**
 * Issues an administration token without exposing private credentials to session persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export interface AdminTokenGateway {
  issue(credentials: AdminTokenCredentials): Promise<IssuedAdminToken>;
}
