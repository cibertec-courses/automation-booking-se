package pe.edu.cibertec.booking.stepdefinitions;

import io.cucumber.java.Transpose;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.ensure.Ensure;
import pe.edu.cibertec.booking.models.Estadia;
import pe.edu.cibertec.booking.models.Habitacion;
import pe.edu.cibertec.booking.models.Huesped;
import pe.edu.cibertec.booking.questions.*;
import pe.edu.cibertec.booking.tasks.AbrirReserva;
import pe.edu.cibertec.booking.tasks.CompletarReserva;
import pe.edu.cibertec.booking.utils.ClavesMemoria;

import static net.serenitybdd.screenplay.actors.OnStage.theActorInTheSpotlight;

public class ReservaStepDefinitions {

    @Given("que {actor} quiere reservar la habitacion {habitacion} por {int} noches")
    public void quiereReservarLaHabitacion(Actor actor, Habitacion habitacion, int noches){
        actor.wasAbleTo(
                AbrirReserva.deLaHbaitacion(habitacion).porNoches(noches)
        );
    }

    @When("completa la reserva con los siguientes datos")
    public void completaLaReserva(@Transpose Huesped huesped){
        theActorInTheSpotlight().attemptsTo(
                CompletarReserva.conLosDatos(huesped)
        );
    }

    @Then("ve que su reserva fue confirmada")
    public void veQueSuReservaFueConfirmada(){
        theActorInTheSpotlight().attemptsTo(
                Ensure.that(ElTituloDeConfirmacion.mostrado()).isEqualTo("Booking Confirmed")
        );
    }

    @Then("ve las fechas de su estadia en la confirmacion")
    public void veLasFechaDeSuEstadia(){
        Actor actor = theActorInTheSpotlight();
        Estadia estadia = actor.recall(ClavesMemoria.ESTADIA);

        actor.attemptsTo(
                Ensure.that(LasFechasConfirmadas.mostradas()).isEqualTo(estadia.comoTextoDeConfirmacion())
        );
    }

    @Then("ve que el total a paga es {string}")
    public void veQueElTotalAPagaEs(String total){
        theActorInTheSpotlight().attemptsTo(
                Ensure.that(ElTotalAPagar.mostrado()).isEqualTo(total)
        );
    }

    @Then("ve el error al reservar {string}")
    public void veElErrorDeReserva(String error){
        theActorInTheSpotlight().attemptsTo(
                Ensure.that(LosErroresDeReserva.mostrados()).contains(error)
        );
    }



}
