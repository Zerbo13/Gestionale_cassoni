
package mattiazerbini.gestionale_cassoni.controller;

import jakarta.validation.Valid;
import mattiazerbini.gestionale_cassoni.dto.UtenteRequest;
import mattiazerbini.gestionale_cassoni.dto.UtenteUpdateRequest;
import mattiazerbini.gestionale_cassoni.entities.Mezzo;
import mattiazerbini.gestionale_cassoni.entities.Ruolo;
import mattiazerbini.gestionale_cassoni.entities.Utente;
import mattiazerbini.gestionale_cassoni.exceptions.BadRequestException;
import mattiazerbini.gestionale_cassoni.exceptions.NotFoundException;
import mattiazerbini.gestionale_cassoni.services.MezzoService;
import mattiazerbini.gestionale_cassoni.services.UtenteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/utenti")
@CrossOrigin(origins = "*")
public class UtenteController {

    private final UtenteService utenteService;
    private final MezzoService mezzoService;

    public UtenteController(
            UtenteService utenteService,
            MezzoService mezzoService
    ) {
        this.utenteService = utenteService;
        this.mezzoService = mezzoService;
    }

    // RESTITUISCE TUTTI GLI UTENTI
    @GetMapping
    public List<Utente> getTuttiGliUtenti() {
        return utenteService.trovaTuttiGliUtenti();
    }

    // RESTITUISCE GLI UTENTI ATTIVI
    @GetMapping("/attivi")
    public List<Utente> getUtentiAttivi() {
        return utenteService.trovaUtentiAttivi();
    }

    // CERCA UN UTENTE PER ID
    @GetMapping("/{id}")
    public ResponseEntity<Utente> getUtentePerId(
            @PathVariable Long id
    ) {

        Utente utente = utenteService
                .trovaUtentePerId(id)
                .orElseThrow(() ->
                        new NotFoundException("Utente non trovato")
                );

        return ResponseEntity.ok(utente);
    }

    // CREA UN NUOVO UTENTE
    @PostMapping
    public Utente creaUtente(
            @Valid @RequestBody UtenteRequest request
    ) {

        Utente utente = new Utente();

        utente.setNome(request.getNome());
        utente.setCognome(request.getCognome());
        utente.setNickname(request.getNickname());
        utente.setPassword(request.getPassword());

        utente.setRuolo(
                Ruolo.valueOf(request.getRuolo().toUpperCase())
        );

        if (request.getMezzoId() != null) {

            Mezzo mezzo = mezzoService
                    .trovaMezzoPerId(request.getMezzoId())
                    .orElseThrow(() ->
                            new NotFoundException("Mezzo non trovato")
                    );

            utente.setMezzo(mezzo);
        }

        utente.setAttivo(true);

        return utenteService.salvaUtente(utente);
    }

    // MODIFICA I DATI DI UN UTENTE
    @PutMapping("/{id}")
    public Utente modificaUtente(
            @PathVariable Long id,
            @Valid @RequestBody UtenteUpdateRequest request
    ) {

        Utente utente = utenteService
                .trovaUtentePerId(id)
                .orElseThrow(() ->
                        new NotFoundException("Utente non trovato")
                );

        utente.setNome(request.getNome());
        utente.setCognome(request.getCognome());
        utente.setNickname(request.getNickname());

        utente.setRuolo(
                Ruolo.valueOf(request.getRuolo().toUpperCase())
        );

        if (request.getMezzoId() != null) {

            Mezzo mezzo = mezzoService
                    .trovaMezzoPerId(request.getMezzoId())
                    .orElseThrow(() ->
                            new NotFoundException("Mezzo non trovato")
                    );

            utente.setMezzo(mezzo);

        } else {
            utente.setMezzo(null);
        }

        return utenteService.modificaUtente(id, utente);
    }

    // REIMPOSTA LA PASSWORD DI UN UTENTE
    @PutMapping("/{id}/password")
    public ResponseEntity<Void> aggiornaPassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> request
    ) {

        String nuovaPassword = request.get("password");

        if (nuovaPassword == null || nuovaPassword.isBlank()) {
            throw new BadRequestException(
                    "La nuova password è obbligatoria"
            );
        }

        utenteService.aggiornaPassword(
                id,
                nuovaPassword
        );

        return ResponseEntity.noContent().build();
    }

    // DISATTIVA UN UTENTE
    @PutMapping("/{id}/disattiva")
    public ResponseEntity<Utente> disattivaUtente(
            @PathVariable Long id
    ) {

        Utente utente = utenteService.disattivaUtente(id);

        return ResponseEntity.ok(utente);
    }

    // ATTIVA UN UTENTE
    @PutMapping("/{id}/attiva")
    public ResponseEntity<Utente> attivaUtente(
            @PathVariable Long id
    ) {

        Utente utente = utenteService.attivaUtente(id);

        return ResponseEntity.ok(utente);
    }
}
