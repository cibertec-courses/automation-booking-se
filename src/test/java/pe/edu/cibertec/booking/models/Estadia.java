package pe.edu.cibertec.booking.models;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

public record Estadia(LocalDate checkin, LocalDate checkout) {
    private static final int DIAS_MINIMOS = 180;
    private static final int DIAS_MAXIMOS = 720;

    public static Estadia aleatoriaDe(int noches){
        int diasHastaLaLlegada = ThreadLocalRandom.current().nextInt(DIAS_MINIMOS, DIAS_MAXIMOS);
        LocalDate checkIn = LocalDate.now().plusDays(diasHastaLaLlegada);
        return new Estadia(checkIn, checkIn.plusDays(noches));
    }

    public String comoTextoDeConfirmacion (){
        return checkin + " - " + checkout;
    }

}
