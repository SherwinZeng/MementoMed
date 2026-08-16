package com.sherwinzeng.mementomed.identity.application.auth.binding;

import com.sherwinzeng.mementomed.identity.domain.auth.IssuedLoginTokens;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginPrincipal;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;

/**
 * Atomic database result for one completed social and phone identity binding.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param principal verified social login principal reconstructed from protected state
 * @param user canonical Memento Med identity user
 * @param newUser whether this operation created the canonical user
 * @param tokens issued application token pair
 */
public record SocialPhoneBindingTransactionResult(
        SocialLoginPrincipal principal,
        IdentityUser user,
        boolean newUser,
        IssuedLoginTokens tokens
) {
}
