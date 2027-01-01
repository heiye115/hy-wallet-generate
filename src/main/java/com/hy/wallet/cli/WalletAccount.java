package com.hy.wallet.cli;

import com.hy.wallet.model.Chain;

/** One exportable chain account. */
record WalletAccount(
        Chain chain,
        String address,
        String privateKey,
        String derivationPath
) {
}
