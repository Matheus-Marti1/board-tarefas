package br.com.dio.service;

import br.com.dio.model.Block;
import br.com.dio.model.Card;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class BlockService {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public String getActiveBlockDetails(Card card) {
        Optional<Block> activeBlockOpt = card.getBlocks().stream()
                .filter(b -> b.getUnblockTimestamp() == null)
                .findFirst();

        if (activeBlockOpt.isPresent()) {
            Block activeBlock = activeBlockOpt.get();
            return String.format("      Motivo do Bloqueio: %s (em %s)",
                    activeBlock.getBlockReason(),
                    activeBlock.getBlockTimestamp().format(formatter));
        }

        return "";
    }
}
