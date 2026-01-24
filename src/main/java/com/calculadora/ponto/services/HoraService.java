package com.calculadora.ponto.services;

import com.calculadora.ponto.config.RegrasDoTrabalho;
import com.calculadora.ponto.dto.ExpedienteDTO;
import com.calculadora.ponto.dto.ReportDTO;
import com.calculadora.ponto.entities.Expediente;
import com.calculadora.ponto.entities.Funcionario;
import com.calculadora.ponto.entities.Resultado;
import com.calculadora.ponto.repository.ExpedienteRepository;
import com.calculadora.ponto.repository.FuncionarioRepository;
import com.calculadora.ponto.repository.ResultadoRepository;
import com.calculadora.ponto.util.TimeUtils;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.IsoFields;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HoraService {

    private final FuncionarioRepository funcionarioRepository;
    private final ExpedienteRepository expedienteRepository;
    private final ResultadoRepository resultadoRepository;
    private final RegrasDoTrabalho regras;

    public HoraService(
            FuncionarioRepository funcionarioRepository,
            ExpedienteRepository expedienteRepository,
            ResultadoRepository resultadoRepository,
            RegrasDoTrabalho regras
    ) {
        this.funcionarioRepository = funcionarioRepository;
        this.expedienteRepository = expedienteRepository;
        this.resultadoRepository = resultadoRepository;
        this.regras = regras;
    }

    // ================== CRIAR EXPEDIENTE ==================

    @Transactional
    public Expediente criarExpediente(Long funcionarioId, ExpedienteDTO dto) {

        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));

        LocalDate data = LocalDate.parse(dto.data);
        LocalTime inicio = LocalTime.parse(dto.horaInicioExpediente);
        LocalTime fim = LocalTime.parse(dto.horaFimExpediente);

        LocalTime inicioIntervalo = dto.horaIncioIntervalo != null
                ? LocalTime.parse(dto.horaIncioIntervalo)
                : null;

        LocalTime fimIntervalo = dto.horaFimIntervalo != null
                ? LocalTime.parse(dto.horaFimIntervalo)
                : null;

        // -------- validações --------

        if (inicio.equals(fim))
            throw new RuntimeException("Início e fim não podem ser iguais");

        if (inicioIntervalo != null && fimIntervalo != null) {

            long minutosIntervalo = Duration.between(inicioIntervalo, fimIntervalo).toMinutes();

            if (minutosIntervalo < regras.getTempoIntervalo())
                throw new RuntimeException("Duração do intervalo inferior ao mínimo permitido");
        }

        List<Expediente> existente =
                expedienteRepository.findByFuncionarioIdAndData(funcionarioId, data);

        if (!existente.isEmpty())
            throw new RuntimeException("Já existe registro para este funcionário nesta data");

        Expediente ex = Expediente.builder()
                .funcionario(funcionario)
                .data(data)
                .horaInicioExpediente(inicio)
                .horaIncioIntervalo(inicioIntervalo)
                .horaFimIntervalo(fimIntervalo)
                .horaFimExpediente(fim)
                .build();

        return expedienteRepository.save(ex);
    }

    // ================== BUSCAR ==================

    public List<Expediente> findEntradas(Long funcionarioId, LocalDate from, LocalDate to) {
        return expedienteRepository
                .findByFuncionarioIdAndDataBetweenOrderByData(funcionarioId, from, to);
    }

    // ================== CÁLCULO ==================

    @Transactional
    public ReportDTO calcularPeriodo(Long funcionarioId, LocalDate from, LocalDate to) {

        List<Expediente> entradas = findEntradas(funcionarioId, from, to);

        long totalHorasTrabalhadas = 0L;
        long totalHorasTrabalhadasNoturno = 0L;
        long totalHorasDoDia = 0L;

        Map<Integer, Long> pagoSemanalmente = new HashMap<>();
        Map<Integer, Long> extraSemanalmente = new HashMap<>();

        for (Expediente ex : entradas) {

            long trabalhado = TimeUtils.horasTrabalhadas(ex);

            long noite = TimeUtils.secondsInsideNight(
                    ex,
                    regras.getNightStartAsTime(),
                    regras.getNightEndAsTime()
            );

            double fatorNoturno = 60.0 / 52.5;
            long noturnoEquivalente = Math.round(noite * fatorNoturno);

            long pagoEquivalente = trabalhado - noite + noturnoEquivalente;

            long extraDoDia = Math.max(
                    0,
                    pagoEquivalente - regras.getMaximoHorasProDia() * 3600
            );

            int semana = ex.getData().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);

            pagoSemanalmente.put(
                    semana,
                    pagoSemanalmente.getOrDefault(semana, 0L) + pagoEquivalente
            );

            extraSemanalmente.put(
                    semana,
                    extraSemanalmente.getOrDefault(semana, 0L) + extraDoDia
            );

            totalHorasTrabalhadas += trabalhado;
            totalHorasTrabalhadasNoturno += noite;
            totalHorasDoDia += pagoEquivalente;
        }

        // -------- ajuste semanal --------

        long ajusteExtraSemanalTotal = 0L;

        for (Map.Entry<Integer, Long> e : pagoSemanalmente.entrySet()) {

            int semana = e.getKey();
            long pago = e.getValue();

            long extrasDiariosNaSemana =
                    extraSemanalmente.getOrDefault(semana, 0L);

            long extraDaSemana = Math.max(
                    0L,
                    pago - regras.getMaximoHorasPorSemana() * 3600L - extrasDiariosNaSemana
            );

            ajusteExtraSemanalTotal += extraDaSemana;
        }

        long totalExtrasDiarios = extraSemanalmente.values()
                .stream()
                .mapToLong(Long::longValue)
                .sum();

        long totalHorasExtras = totalExtrasDiarios + ajusteExtraSemanalTotal;

        // -------- persistir resultado --------

        Resultado resultado = Resultado.builder()
                .funcionarioId(funcionarioId)
                .dataInicio(from)
                .dataFim(to)
                .totalHorasTrabalhadas(totalHorasTrabalhadas)
                .totalHorasExtras(totalHorasExtras)
                .totalHorasExtrasNoturnas(totalHorasTrabalhadasNoturno)
                .build();

        resultadoRepository.save(resultado);

        // -------- DTO --------

        ReportDTO dto = new ReportDTO();

        // valores formatados
        dto.totalHorasTrabalhadas = formatSeconds(totalHorasTrabalhadas);
        dto.totalHorasExtras = formatSeconds(totalHorasExtras);
        dto.totalHorasExtrasNoturnas = formatSeconds(totalHorasTrabalhadasNoturno);

        return dto;
    }

    // ================== FORMAT ==================

    private String formatSeconds(long seconds) {
        long s = seconds % 60;
        long m = (seconds / 60) % 60;
        long h = seconds / 3600;
        return String.format("%02d:%02d:%02d", h, m, s);
    }
}
