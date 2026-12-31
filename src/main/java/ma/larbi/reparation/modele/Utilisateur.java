package ma.larbi.reparation.modele;

import ma.larbi.reparation.commun.MotDePasse;

public abstract class Utilisateur {
    protected int id;
    protected String nom;
    protected String prenom;
    protected String cin;
    protected int age;
    protected String login;
    /** Empreinte du mot de passe, jamais le mot de passe en clair. */
    protected String motDePasse;
    protected boolean premiereConnexion;
    protected boolean actif = true;

    public boolean authentifier(String saisie) {
        return MotDePasse.verifier(saisie, motDePasse);
    }

    public void redefinirMotDePasse(String nouveau) {
        motDePasse = MotDePasse.hacher(nouveau);
        premiereConnexion = false;
    }

    public String getNomComplet() { return prenom + " " + nom; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String empreinte) { this.motDePasse = empreinte; }
    public boolean isPremiereConnexion() { return premiereConnexion; }
    public void setPremiereConnexion(boolean premiereConnexion) { this.premiereConnexion = premiereConnexion; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}
