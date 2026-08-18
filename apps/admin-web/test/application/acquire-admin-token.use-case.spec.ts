import { describe, expect, it, vi } from 'vitest';

import { AcquireAdminTokenUseCase } from '@/application/auth/acquire-admin-token.use-case';
import type { AdminTokenGateway } from '@/domain/auth/gateways/admin-token.gateway';

describe('AcquireAdminTokenUseCase', () => {
  it('normalizes the identity credential and keeps the passphrase ephemeral', async () => {
    const issue = vi.fn<AdminTokenGateway['issue']>().mockResolvedValue({
      accessToken: 'issued-admin-token',
    });
    const useCase = new AcquireAdminTokenUseCase({ issue });

    const result = await useCase.execute({
      identityCredential: '11010119900101001x',
      passphrase: 'test-medical-admin-passphrase',
    });

    expect(result.accessToken).toBe('issued-admin-token');
    expect(issue).toHaveBeenCalledWith(
      expect.objectContaining({
        identityCredential: '11010119900101001X',
        passphrase: 'test-medical-admin-passphrase',
      }),
    );
  });

  it('rejects malformed identity credentials before network access', async () => {
    const issue = vi.fn<AdminTokenGateway['issue']>();
    const useCase = new AcquireAdminTokenUseCase({ issue });

    expect(() =>
      useCase.execute({ identityCredential: 'invalid', passphrase: 'test' }),
    ).toThrow('18 位身份证号');
    expect(issue).not.toHaveBeenCalled();
  });
});
