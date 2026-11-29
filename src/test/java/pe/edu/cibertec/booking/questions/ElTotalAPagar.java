package pe.edu.cibertec.booking.questions;

import net.serenitybdd.screenplay.Question;

import static pe.edu.cibertec.booking.userinterfaces.PaginaReserva.TOTAL;

public class ElTotalAPagar {

    public static Question<String> mostrado() {
        return Question.about("el total a pagar de la reserva")
                .answeredBy(actor ->
                        TOTAL.resolveFor(actor).waitUntilVisible().getText());
    }

    private ElTotalAPagar() {

    }
}