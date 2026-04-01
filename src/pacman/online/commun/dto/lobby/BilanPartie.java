package pacman.online.commun.dto.lobby;

import org.json.JSONObject;

import pacman.online.commun.dto.RequetesJSON;
import pacman.online.commun.dto.TransformableJSON;
import pacman.online.commun.moteur.TypeAgent;

/** Classe représentant le score à la fin d'une partie */
public class BilanPartie implements TransformableJSON{
    private TypeAgent vainqueur;
    private int scoreFantome;
    private int scorePacman;

    public BilanPartie(TypeAgent vainqueur, int scoreFantome, int scorePacman) {
        this.vainqueur = vainqueur;
        this.scoreFantome = scoreFantome;
        this.scorePacman = scorePacman;
    }

    public TypeAgent getVainqueur() {return vainqueur;}
    public int getScoreFantome() {return scoreFantome;}
    public int getScorePacman() {return scorePacman;}

    /**
     * Crée une instance de BilanPartie à partir d'un objet JSON.œ
     * @param json L'objet JSON contenant les données du score de fin de partie.
     * @return Une instance de BilanPartie ou null en cas d'erreur de parsing.
     */
    public static BilanPartie fromJSON(JSONObject json) {
        TypeAgent vainqueur = TypeAgent.valueOf(json.getString(RequetesJSON.Attributs.BilanPartieAttr.VAINQUEUR));
        int scoreFantome = json.getInt(RequetesJSON.Attributs.BilanPartieAttr.SCORE_FANTOME);
        int scorePacman = json.getInt(RequetesJSON.Attributs.BilanPartieAttr.SCORE_PACMAN);
        return new BilanPartie(vainqueur, scoreFantome, scorePacman);
    }

    @Override
    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put(RequetesJSON.Attributs.BilanPartieAttr.VAINQUEUR, vainqueur.name());
        json.put(RequetesJSON.Attributs.BilanPartieAttr.SCORE_FANTOME, scoreFantome);
        json.put(RequetesJSON.Attributs.BilanPartieAttr.SCORE_PACMAN, scorePacman);
        return json;
    }
}