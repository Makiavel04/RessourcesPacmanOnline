package pacman.online.commun.dto.game;

import org.json.JSONObject;

import pacman.online.commun.dto.RequetesJSON;
import pacman.online.commun.moteur.Maze;


/**
 * Classe représentant l'état d'une partie de Pacman à un moment donné.
 */
public class EtatPacmanGame extends EtatGame{
    private int scorePacmans;
    private int scoreFantomes;
    private Maze plateau;
    private int viesPacmans;
    private boolean capsuleActive;


    public EtatPacmanGame(int tour, int scorePacmans, int scoreFantomes, Maze plateau, int viesPacmans, boolean capsuleActive) {
        super(tour);
        this.scorePacmans = scorePacmans;
        this.scoreFantomes = scoreFantomes;
        this.plateau = plateau;
        this.viesPacmans = viesPacmans;
        this.capsuleActive = capsuleActive;
    }

    public int getScorePacmans() {return scorePacmans;}
    public int getScoreFantomes() {return scoreFantomes;}
    public Maze getPlateau() {return plateau;}
    public int getViesPacmans() {return viesPacmans;}
    public boolean isCapsuleActive() {return capsuleActive;}

    /**
     * Crée une instance d'EtatPacmanGame à partir d'un objet JSON.
     * @param json L'objet JSON contenant les données de l'état du jeu.
     * @return Une instance d'EtatPacmanGame ou null en cas d'erreur de parsing.
     */
    public static EtatPacmanGame fromJSON(JSONObject json) {
        try {
            int tour = json.getInt(RequetesJSON.Attributs.PartieAttr.TOUR);
            int scorePacmans = json.getInt(RequetesJSON.Attributs.PartieAttr.SCORE_PACMANS);
            int scoreFantomes = json.getInt(RequetesJSON.Attributs.PartieAttr.SCORE_FANTOMES);
            Maze plateau = Maze.fromJSON(json.getJSONObject(RequetesJSON.Attributs.PartieAttr.PLATEAU));
            int viesPacmans = json.getInt(RequetesJSON.Attributs.PartieAttr.VIES_PACMANS);
            boolean capsuleActive = json.getBoolean(RequetesJSON.Attributs.PartieAttr.CAPSULE_ACTIVE);
            return new EtatPacmanGame(tour, scorePacmans, scoreFantomes, plateau, viesPacmans, capsuleActive);
        } catch (Exception e) {
            System.out.println("Error parsing JSON to EtatPacmanGame: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public JSONObject toJSON() {
        JSONObject json = super.toJSON(); // Inclut le tour
        json.put(RequetesJSON.Attributs.PartieAttr.SCORE_PACMANS, this.scorePacmans);
        json.put(RequetesJSON.Attributs.PartieAttr.SCORE_FANTOMES, this.scoreFantomes);
        json.put(RequetesJSON.Attributs.PartieAttr.PLATEAU, this.plateau.toJSON());
        
        

        json.put(RequetesJSON.Attributs.PartieAttr.VIES_PACMANS, this.viesPacmans);
        json.put(RequetesJSON.Attributs.PartieAttr.CAPSULE_ACTIVE, this.capsuleActive);
        return json;
    }


    @Override
    public JSONObject toPartialJSON() {
        JSONObject json = new JSONObject();
        json.put(RequetesJSON.Attributs.PartieAttr.TOUR, this.tour);
        json.put(RequetesJSON.Attributs.PartieAttr.SCORE_PACMANS, this.scorePacmans);
        json.put(RequetesJSON.Attributs.PartieAttr.SCORE_FANTOMES, this.scoreFantomes);

        json.put(RequetesJSON.Attributs.PartieAttr.PLATEAU, this.plateau.toPartialJSON());

        json.put(RequetesJSON.Attributs.PartieAttr.VIES_PACMANS, this.viesPacmans);
        json.put(RequetesJSON.Attributs.PartieAttr.CAPSULE_ACTIVE, this.capsuleActive);
    
        return json;
    }

    @Override
    public void updateFromPartialJSON(JSONObject json) {
        if (json.has(RequetesJSON.Attributs.PartieAttr.TOUR)) {
            this.tour = json.getInt(RequetesJSON.Attributs.PartieAttr.TOUR);
        }
        if (json.has(RequetesJSON.Attributs.PartieAttr.SCORE_PACMANS)) {
            this.scorePacmans = json.getInt(RequetesJSON.Attributs.PartieAttr.SCORE_PACMANS);
        }
        if (json.has(RequetesJSON.Attributs.PartieAttr.SCORE_FANTOMES)) {
            this.scoreFantomes = json.getInt(RequetesJSON.Attributs.PartieAttr.SCORE_FANTOMES);
        }
        if (json.has(RequetesJSON.Attributs.PartieAttr.PLATEAU)) {
            this.plateau.updateFromPartialJSON(json.getJSONObject(RequetesJSON.Attributs.PartieAttr.PLATEAU));
        }
        if (json.has(RequetesJSON.Attributs.PartieAttr.VIES_PACMANS)) {
            this.viesPacmans = json.getInt(RequetesJSON.Attributs.PartieAttr.VIES_PACMANS);
        }
        if (json.has(RequetesJSON.Attributs.PartieAttr.CAPSULE_ACTIVE)) {
            this.capsuleActive = json.getBoolean(RequetesJSON.Attributs.PartieAttr.CAPSULE_ACTIVE);
        }
    
    }
}
