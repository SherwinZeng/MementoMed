import type {
  AdminTokenGateway,
  IssuedAdminToken,
} from '@/domain/auth/gateways/admin-token.gateway';

export interface AcquireAdminTokenCommand {
  readonly identityCredential: string;
  readonly passphrase: string;
}

/**
 * Validates ephemeral administration credentials before requesting a gateway-issued token.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class AcquireAdminTokenUseCase {
  public constructor(private readonly gateway: AdminTokenGateway) {}

  public execute(command: AcquireAdminTokenCommand): Promise<IssuedAdminToken> {
    const identityCredential = command.identityCredential.trim().toUpperCase();
    if (!/^\d{17}[\dX]$/.test(identityCredential)) {
      throw new TypeError('请输入有效的 18 位身份证号。');
    }
    if (command.passphrase.length === 0) {
      throw new TypeError('请输入管理端密语。');
    }
    return this.gateway.issue({
      identityCredential,
      passphrase: command.passphrase,
      deviceId: this.workstationId(),
      deviceName: this.workstationName(),
    });
  }

  private workstationId(): string {
    return `admin_web_${crypto.randomUUID()}`;
  }

  private workstationName(): string {
    const platform = navigator.platform;
    return platform ? `Memento Med Admin Web (${platform})` : 'Memento Med Admin Web';
  }
}
