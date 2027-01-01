package com.hy.wallet.cli;

import com.hy.wallet.model.WalletInfo;

/** One generated/restored wallet together with display and HD indexes. */
record GeneratedWallet(
        int sequence,
        int addressIndex,
        WalletInfo wallet
) {
}
