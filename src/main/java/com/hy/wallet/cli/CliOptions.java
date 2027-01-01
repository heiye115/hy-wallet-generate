package com.hy.wallet.cli;

import com.hy.wallet.i18n.Language;
import com.hy.wallet.model.Chain;

import java.nio.file.Path;
import java.util.Set;

/**
 * Normalized non-interactive command-line request.
 * @param command requested command
 * @param language output language
 * @param count wallets to generate
 * @param chains chains to derive and print
 * @param format output format
 * @param output optional file; stdout when absent
 * @param mask whether mnemonic/private keys are redacted
 * @param mnemonic normalized mnemonic for derive
 * @param mnemonicFile alternative mnemonic source for derive
 * @param index HD address index for derive
 */
public record CliOptions(
        CliCommand command,
        Language language,
        int count,
        Set<Chain> chains,
        OutputFormat format,
        Path output,
        boolean mask,
        String mnemonic,
        Path mnemonicFile,
        int index
) {
}
