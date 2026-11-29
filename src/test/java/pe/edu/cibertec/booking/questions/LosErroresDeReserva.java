package pe.edu.cibertec.booking.questions;

import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.questions.Text;

import java.util.Collection;

import static pe.edu.cibertec.booking.userinterfaces.PaginaReserva.ERRORES;

public class LosErroresDeReserva {

    public static Question<Collection<String>> mostrados(){
        return Question.about("los errores del formulario de reserva")
                .answeredBy( actor -> {
                    ERRORES.resolveFor(actor).waitUntilVisible();
                    return Text.ofEach(ERRORES).answeredBy(actor);
                });

    }
    private LosErroresDeReserva() {}

}
