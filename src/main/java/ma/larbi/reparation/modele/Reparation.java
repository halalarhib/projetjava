package ma.larbi.reparation.modele;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ma.larbi.reparation.commun.Argent;

public class Reparation {
    private int id;
    private String codeSuivi;
    private LocalDateTime dateCreation;
    private LocalDateTime dateMaj;
    private double total;
    private EtatReparation etat = EtatReparation.EN_COURS;
    private Client client;
    private String nomBoutique;
    private final List<Appareil> appareils = new ArrayList<>();

    public void ajouterAppareil(Appareil a) {
        appareils.add(a);
        total = calculerTotal();
        etat = calculerEtat();
    }

    public double calculerTotal() {
        return Argent.arrondir(appareils.stream().mapToDouble(Appareil::getCout).sum());
    }

    public double calculerAvance() {
        return Argent.arrondir(appareils.stream().mapToDouble(Appareil::getAvance).sum());
    }

    public double calculerReste() { return Argent.arrondir(calculerTotal() - calculerAvance()); }

    /** Bloqué si un appareil est bloqué, terminé si tous le sont, sinon en cours. */
    public EtatReparation calculerEtat() {
        if (appareils.isEmpty()) return EtatReparation.EN_COURS;
        if (tousDansEtat(EtatReparation.ANNULE)) return EtatReparation.ANNULE;
        if (tousDansEtat(EtatReparation.LIVRE)) return EtatReparation.LIVRE;
        if (tousDansEtat(EtatReparation.TERMINE)) return EtatReparation.TERMINE;
        if (appareils.stream().anyMatch(a -> a.getEtat() == EtatReparation.BLOQUE)) return EtatReparation.BLOQUE;
        return EtatReparation.EN_COURS;
    }

    public void annuler() { changerTousLesEtats(EtatReparation.ANNULE); }

    public void livrer() { changerTousLesEtats(EtatReparation.LIVRE); }

    public String getNomsAppareils() {
        return appareils.stream().map(Appareil::getModele).collect(Collectors.joining(" · "));
    }

    private boolean tousDansEtat(EtatReparation e) {
        return appareils.stream().allMatch(a -> a.getEtat() == e);
    }

    private void changerTousLesEtats(EtatReparation e) {
        appareils.forEach(a -> a.setEtat(e));
        etat = e;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodeSuivi() { return codeSuivi; }
    public void setCodeSuivi(String codeSuivi) { this.codeSuivi = codeSuivi; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public LocalDateTime getDateMaj() { return dateMaj; }
    public void setDateMaj(LocalDateTime dateMaj) { this.dateMaj = dateMaj; }
    public double getTotal() { return total; }
    public EtatReparation getEtat() { return etat; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public String getNomBoutique() { return nomBoutique; }
    public void setNomBoutique(String nomBoutique) { this.nomBoutique = nomBoutique; }
    public List<Appareil> getAppareils() { return appareils; }
}
