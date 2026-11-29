package pe.edu.cibertec.booking.questions;

import net.serenitybdd.screenplay.Question;

import static pe.edu.cibertec.booking.userinterfaces.PaginaReserva.TITULO_CONFIRMACION;

public class ElTituloDeConfirmacion {
    public static Question<String> mostrado() {
        return  Question.about("el titulo de confirmacion de la reserva")
                .answeredBy(actor ->
                        TITULO_CONFIRMACION.resolveFor(actor).waitUntilVisible().getText());
    }

    private  ElTituloDeConfirmacion(){

    }
}
