package com.hy.wallet.core;

import com.hy.wallet.i18n.Language;
import com.hy.wallet.i18n.Messages;
import org.bitcoinj.crypto.MnemonicCode;
import org.bitcoinj.crypto.MnemonicException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Normalizes and strictly validates BIP39 English mnemonics. */
public final class MnemonicParser {
    private MnemonicParser() {
    }

    /**
     * Normalize whitespace and case, then validate a 12-word BIP39 mnemonic.
     * @param line user-provided mnemonic
     * @param lang error language
     * @return normalized mnemonic
     * @throws IllegalArgumentException with a localized user-facing message
     */
    public static List<String> parse(String line, Language lang) {
        String normalized = line == null ? "" : line.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        if (!normalized.matches("^[a-z]+( [a-z]+){11}$")) {
            throw new IllegalArgumentException(Messages.get(Messages.ERR_MNEMONIC_FORMAT, lang));
        }

        List<String> mnemonic = new ArrayList<>(Arrays.asList(normalized.split(" ")));
        try {
            MnemonicCode.INSTANCE.check(mnemonic);
            return mnemonic;
        } catch (MnemonicException.MnemonicLengthException e) {
            throw new IllegalArgumentException(Messages.get(Messages.ERR_MNEMONIC_LENGTH, lang) + e.getMessage(), e);
        } catch (MnemonicException.MnemonicWordException e) {
            throw new IllegalArgumentException(Messages.get(Messages.ERR_MNEMONIC_WORD, lang) + e.getMessage(), e);
        } catch (MnemonicException.MnemonicChecksumException e) {
            throw new IllegalArgumentException(Messages.get(Messages.ERR_MNEMONIC_CHECKSUM, lang) + e.getMessage(), e);
        } catch (Exception e) {
            throw new IllegalArgumentException(Messages.get(Messages.ERR_MNEMONIC_UNKNOWN, lang) + e.getMessage(), e);
        }
    }
}
