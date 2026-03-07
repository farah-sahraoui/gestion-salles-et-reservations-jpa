package com.example.service;

import com.example.model.Reservation;
import com.example.model.Salle;
import com.example.model.StatutReservation;
import com.example.model.Utilisateur;
import com.example.repository.ReservationRepository;
import com.example.repository.SalleRepository;
import com.example.repository.SalleRepositoryImpl;
import com.example.repository.UtilisateurRepository;
import com.example.util.ValidationException;
import com.example.util.PaginationResult;

import javax.persistence.EntityManagerFactory;
import javax.persistence.OptimisticLockException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final SalleRepository salleRepository;
    private final UtilisateurRepository utilisateurRepository;

    public ReservationService(EntityManagerFactory emf) {
        this.reservationRepository = new ReservationRepository(emf);
        this.salleRepository = new SalleRepositoryImpl(emf);
        this.utilisateurRepository = new UtilisateurRepository(emf);
    }

    public ReservationService(ReservationRepository reservationRepository,
                              SalleRepository salleRepository,
                              UtilisateurRepository utilisateurRepository) {
        this.reservationRepository = reservationRepository;
        this.salleRepository = salleRepository;
        this.utilisateurRepository = utilisateurRepository;
    }


    public Reservation createReservation(Long salleId, Long utilisateurId,
                                         LocalDateTime dateDebut, LocalDateTime dateFin,
                                         String motif) throws ValidationException {

        Map<String, String> erreurs = new HashMap<>();

        if (salleId == null) {
            erreurs.put("salle", "La salle est obligatoire");
        }
        if (utilisateurId == null) {
            erreurs.put("utilisateur", "L'utilisateur est obligatoire");
        }
        if (dateDebut == null) {
            erreurs.put("dateDebut", "La date de début est obligatoire");
        }
        if (dateFin == null) {
            erreurs.put("dateFin", "La date de fin est obligatoire");
        }
        if (motif == null || motif.trim().isEmpty()) {
            erreurs.put("motif", "Le motif est obligatoire");
        }

        if (dateDebut != null && dateFin != null) {
            if (dateDebut.isAfter(dateFin)) {
                erreurs.put("dates", "La date de début doit être antérieure à la date de fin");
            }
            if (dateDebut.isBefore(LocalDateTime.now())) {
                erreurs.put("dateDebut", "La date de début ne peut pas être dans le passé");
            }
        }

        if (!erreurs.isEmpty()) {
            throw new ValidationException("Erreurs de validation", erreurs);
        }
        Salle salle = salleRepository.findById(salleId);
        if (salle == null) {
            throw new ValidationException("Salle introuvable avec l'ID: " + salleId);
        }

        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId);
        if (utilisateur == null) {
            throw new ValidationException("Utilisateur introuvable avec l'ID: " + utilisateurId);
        }

        List<Reservation> conflits = reservationRepository.findConflictingReservations(salle, dateDebut, dateFin);
        if (!conflits.isEmpty()) {
            throw new ValidationException("La salle est déjà réservée sur ce créneau");
        }

        Reservation reservation = new Reservation(dateDebut, dateFin, motif);
        reservation.setStatut(StatutReservation.CONFIRMEE);

        utilisateur.addReservation(reservation);
        salle.addReservation(reservation);

        return reservationRepository.save(reservation);
    }


    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public PaginationResult<Reservation> getReservationsPaginated(int page, int pageSize) {
        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 10;

        long totalItems = reservationRepository.count();
        List<Reservation> items = reservationRepository.findWithPagination(page, pageSize);

        return new PaginationResult<>(items, page, pageSize, totalItems);
    }

    public List<Reservation> getReservationsForRoom(Long salleId) throws ValidationException {
        Salle salle = salleRepository.findById(salleId);
        if (salle == null) {
            throw new ValidationException("Salle introuvable avec l'ID: " + salleId);
        }
        return reservationRepository.findBySalle(salle);
    }

    public List<Reservation> getReservationsForUser(Long utilisateurId) throws ValidationException {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId);
        if (utilisateur == null) {
            throw new ValidationException("Utilisateur introuvable avec l'ID: " + utilisateurId);
        }
        return reservationRepository.findByUtilisateur(utilisateur);
    }

    public List<Reservation> getUpcomingReservationsForUser(Long utilisateurId) throws ValidationException {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId);
        if (utilisateur == null) {
            throw new ValidationException("Utilisateur introuvable avec l'ID: " + utilisateurId);
        }
        return reservationRepository.findUpcomingForUser(utilisateur);
    }

    public List<Reservation> getReservationsByStatus(StatutReservation statut) {
        return reservationRepository.findByStatut(statut);
    }

    public boolean isRoomAvailable(Long salleId, LocalDateTime debut, LocalDateTime fin) {
        Salle salle = salleRepository.findById(salleId);
        if (salle == null) {
            return false;
        }
        List<Reservation> conflits = reservationRepository.findConflictingReservations(salle, debut, fin);
        return conflits.isEmpty();
    }

    public Reservation cancelReservation(Long reservationId) throws ValidationException {
        Reservation reservation = reservationRepository.findById(reservationId);

        if (reservation == null) {
            throw new ValidationException("Réservation introuvable avec l'ID: " + reservationId);
        }

        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            throw new ValidationException("La réservation est déjà annulée");
        }

        if (reservation.getStatut() == StatutReservation.TERMINEE) {
            throw new ValidationException("Impossible d'annuler une réservation terminée");
        }

        reservation.setStatut(StatutReservation.ANNULEE);

        try {
            return reservationRepository.save(reservation);
        } catch (OptimisticLockException e) {
            throw new ValidationException("La réservation a été modifiée par un autre utilisateur");
        }
    }


    public Reservation updateReservation(Long reservationId,
                                         LocalDateTime nouvelleDateDebut,
                                         LocalDateTime nouvelleDateFin,
                                         String nouveauMotif) throws ValidationException {

        Reservation reservation = reservationRepository.findById(reservationId);

        if (reservation == null) {
            throw new ValidationException("Réservation introuvable avec l'ID: " + reservationId);
        }

        Map<String, String> erreurs = new HashMap<>();
        LocalDateTime dateDebut = nouvelleDateDebut != null ? nouvelleDateDebut : reservation.getDateDebut();
        LocalDateTime dateFin = nouvelleDateFin != null ? nouvelleDateFin : reservation.getDateFin();

        if (dateDebut.isAfter(dateFin)) {
            erreurs.put("dates", "La date de début doit être antérieure à la date de fin");
        }

        if (!erreurs.isEmpty()) {
            throw new ValidationException("Erreurs de validation", erreurs);
        }

        if (nouvelleDateDebut != null) {
            reservation.setDateDebut(nouvelleDateDebut);
        }
        if (nouvelleDateFin != null) {
            reservation.setDateFin(nouvelleDateFin);
        }
        if (nouveauMotif != null && !nouveauMotif.trim().isEmpty()) {
            reservation.setMotif(nouveauMotif);
        }

        try {
            return reservationRepository.save(reservation);
        } catch (OptimisticLockException e) {
            throw new ValidationException("La réservation a été modifiée par un autre utilisateur");
        }
    }

    public long countReservations() {
        return reservationRepository.count();
    }


    public int updatePastReservationsStatus() {
        return reservationRepository.updatePastReservationsStatus();
    }
}
