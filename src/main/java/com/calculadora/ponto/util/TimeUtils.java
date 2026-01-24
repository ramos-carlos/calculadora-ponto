package com.calculadora.ponto.util;

import com.calculadora.ponto.entities.Expediente;

import java.time.LocalTime;

public class TimeUtils {

    // Total de segundos trabalhados (descontando intervalo e virada de dia)
    public static long horasTrabalhadas(Expediente expediente) {

        LocalTime horaInicio = expediente.getHoraInicioExpediente();
        LocalTime horaFim = expediente.getHoraFimExpediente();

        long total = secondsBetweenPossiblyOverMidnight(horaInicio, horaFim);

        if (expediente.getHoraIncioIntervalo() != null && expediente.getHoraFimIntervalo() != null) {
            long intervalo = secondsBetweenPossiblyOverMidnight(
                    expediente.getHoraIncioIntervalo(),
                    expediente.getHoraFimIntervalo()
            );
            total -= intervalo;
        }

        return Math.max(total, 0);
    }

    // Total de segundos dentro do período noturno
    public static long secondsInsideNight(
            Expediente expediente,
            LocalTime inicioNoite,
            LocalTime fimNoite
    ) {

        long total = 0L;

        if (expediente.getHoraIncioIntervalo() != null && expediente.getHoraFimIntervalo() != null) {

            total += secondsOverlapWithNight(
                    expediente.getHoraInicioExpediente(),
                    expediente.getHoraIncioIntervalo(),
                    inicioNoite,
                    fimNoite
            );

            total += secondsOverlapWithNight(
                    expediente.getHoraFimIntervalo(),
                    expediente.getHoraFimExpediente(),
                    inicioNoite,
                    fimNoite
            );

        } else {

            total += secondsOverlapWithNight(
                    expediente.getHoraInicioExpediente(),
                    expediente.getHoraFimExpediente(),
                    inicioNoite,
                    fimNoite
            );
        }

        return Math.max(total, 0);
    }

    // Sobreposição entre dois intervalos considerando virada de dia
    private static long secondsOverlapWithNight(
            LocalTime aStart,
            LocalTime aEnd,
            LocalTime bStart,
            LocalTime bEnd
    ) {

        int aS = aStart.getHour() * 60 + aStart.getMinute();
        int aE = aEnd.getHour() * 60 + aEnd.getMinute();
        int bS = bStart.getHour() * 60 + bStart.getMinute();
        int bE = bEnd.getHour() * 60 + bEnd.getMinute();

        if (aE <= aS) aE += 24 * 60;
        if (bE <= bS) bE += 24 * 60;

        long overlapSeconds = 0L;

        // cobre casos de virada de dia
        for (int shift = 0; shift <= 1440; shift += 1440) {
            int aSshift = aS + shift;
            int aEshift = aE + shift;
            int start = Math.max(aSshift, bS);
            int end = Math.min(aEshift, bE);
            if (end > start) overlapSeconds += (end - start) * 60L;
        }

        return overlapSeconds;
    }

    // Diferença entre horários considerando virada de dia
    private static long secondsBetweenPossiblyOverMidnight(LocalTime start, LocalTime end) {

        int s = start.getHour() * 3600 + start.getMinute() * 60 + start.getSecond();
        int e = end.getHour() * 3600 + end.getMinute() * 60 + end.getSecond();

        if (e < s) e += 24 * 3600;

        return e - s;
    }
}
