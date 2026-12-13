package io.github.valdirneto34.sorteiosapi.domain.service;

import io.github.valdirneto34.sorteiosapi.application.estatistica.SorteioResponseDTO;
import io.github.valdirneto34.sorteiosapi.domain.entity.Cupom;
import io.github.valdirneto34.sorteiosapi.domain.entity.Ganhador;
import io.github.valdirneto34.sorteiosapi.infra.repository.CupomRepository;
import io.github.valdirneto34.sorteiosapi.infra.repository.GanhadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SorteioService {

    private final CupomRepository cupomRepository;
    private final GanhadorRepository ganhadorRepository;
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public List<SorteioResponseDTO> realizarSorteio(String campanhaId, int quantidadeDeGanhadores) {
        UUID id = UUID.fromString(campanhaId);

        if (ganhadorRepository.existsByCampanhaId(id)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "O sorteio desta campanha já foi realizado.");
        }

        long totalCupons = cupomRepository.countByCampanhaId(id);
        if (totalCupons == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não há cupons registrados para esta campanha.");
        }

        int limiteSorteio = (int) Math.min(quantidadeDeGanhadores, totalCupons);

        Set<Integer> indicesSorteados = new HashSet<>();
        while (indicesSorteados.size() < limiteSorteio) {
            indicesSorteados.add(random.nextInt((int) totalCupons));
        }

        List<SorteioResponseDTO> resposta = new ArrayList<>();
        List<Ganhador> ganhadores = new ArrayList<>();

        Sort ordem = Sort.by("id");
        for (int index : indicesSorteados) {
            List<Cupom> cupons = cupomRepository.findByCampanhaId(id, PageRequest.of(index, 1, ordem));
            Cupom vencedor = cupons.getFirst();

            resposta.add(new SorteioResponseDTO(
                    vencedor.getCodigo(),
                    vencedor.getCliente().getNome(),
                    mascararCpf(vencedor.getCliente().getCpf()),
                    vencedor.getLoja().getRazaoSocial(),
                    vencedor.getFuncionario().getNome()
            ));

            ganhadores.add(Ganhador.builder().cupom(vencedor).campanha(vencedor.getCampanha()).build());
        }
        ganhadorRepository.saveAll(ganhadores);
        return resposta;
    }

    private String mascararCpf(String cpf) {
        return "***." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-**";
    }
}
