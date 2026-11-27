
package mattiazerbini.gestionale_cassoni.services;

import mattiazerbini.gestionale_cassoni.entities.Utente;
import mattiazerbini.gestionale_cassoni.exceptions.ConflictException;
import mattiazerbini.gestionale_cassoni.exceptions.NotFoundException;
import mattiazerbini.gestionale_cassoni.repositories.UtenteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UtenteService {

    private final UtenteRepository utenteRepository;
    private final PasswordEncoder passwordEncoder;

    public UtenteService(
            UtenteRepository utenteRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // RESTITUISCE TUTTI GLI UTENTI
    public List<Utente> trovaTuttiGliUtenti() {
        return utenteRepository.findAll();
    }

    // CERCA UN UTENTE PER ID
    public Optional<Utente> trovaUtentePerId(Long id) {
        return utenteRepository.findById(id);
    }

    // CREA UN NUOVO UTENTE
    public Utente salvaUtente(Utente utente) {

        if (utenteRepository.existsByNicknameIgnoreCase(
                utente.getNickname()
        )) {
            throw new ConflictException(
                    "Nickname già in utilizzo!"
            );
        }

        // Codifichiamo la password UNA SOLA VOLTA
        utente.setPassword(
                passwordEncoder.encode(utente.getPassword())
        );

        return utenteRepository.save(utente);
    }

    // MODIFICA I DATI DI UN UTENTE
    public Utente modificaUtente(
            Long id,
            Utente utenteModificato
    ) {

        Utente utente = utenteRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Utente non trovato")
                );

        // Controlliamo che il nuovo nickname non sia già utilizzato
        if (utenteRepository.existsByNicknameIgnoreCaseAndIdNot(
                utenteModificato.getNickname(),
                id
        )) {
            throw new ConflictException(
                    "Nickname già in utilizzo!"
            );
        }

        utente.setNome(utenteModificato.getNome());
        utente.setCognome(utenteModificato.getCognome());
        utente.setNickname(utenteModificato.getNickname());
        utente.setRuolo(utenteModificato.getRuolo());
        utente.setMezzo(utenteModificato.getMezzo());

        // La password esistente viene conservata
        return utenteRepository.save(utente);
    }

    // REIMPOSTA LA PASSWORD DI UN UTENTE
    public Utente aggiornaPassword(
            Long id,
            String nuovaPassword
    ) {

        Utente utente = utenteRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Utente non trovato")
                );

        // Codifichiamo la nuova password UNA SOLA VOLTA
        utente.setPassword(
                passwordEncoder.encode(nuovaPassword)
        );

        return utenteRepository.save(utente);
    }

    // DISATTIVA UN UTENTE
    public Utente disattivaUtente(Long id) {

        Utente utente = utenteRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Utente non trovato")
                );

        utente.setAttivo(false);

        return utenteRepository.save(utente);
    }

    // ATTIVA UN UTENTE
    public Utente attivaUtente(Long id) {

        Utente utente = utenteRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Utente non trovato")
                );

        utente.setAttivo(true);

        return utenteRepository.save(utente);
    }

    // CERCA UN UTENTE PER NICKNAME
    public Utente trovaPerNickname(String nickname) {

        return utenteRepository
                .findByNicknameIgnoreCase(nickname)
                .orElseThrow(() ->
                        new NotFoundException("Credenziali non valide")
                );
    }

    // RESTITUISCE GLI UTENTI ATTIVI
    public List<Utente> trovaUtentiAttivi() {
        return utenteRepository.findByAttivoTrue();
    }
}
