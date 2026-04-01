package pacman.online.commun.moteur;

import org.json.JSONObject;

import pacman.online.commun.dto.PartialJSON;
import pacman.online.commun.dto.RequetesJSON;
import pacman.online.commun.dto.TransformableJSON;

/**
 * Représente l'état d'un agent dans le labyrinthe
 */
public class EtatAgent implements TransformableJSON, PartialJSON{
    /** L'identifiant de l'agent */
    private int idAgent;
    /** La position de l'agent : /!\ null si l'agent est mort et pas encore réapparu */
    private PositionAgent position;
    /** La couleur de l'agent */
    private String couleur;

    public EtatAgent(int idAgent, PositionAgent position, String couleur) {
        this.idAgent = idAgent;
        this.position = position;
        this.couleur = couleur;
    }

    public int getIdAgent() {return idAgent;}
    public PositionAgent getPosition() {return position;}
    public void setPosition(PositionAgent position) {this.position = position;}
    public String getCouleur() {return couleur;}

    /**
     * Crée un objet EtatAgent à partir d'une chaîne JSON
     * @param json la chaîne JSON représentant l'état de l'agent
     * @return un objet EtatAgent ou null en cas d'erreur de parsing
     */
    public static EtatAgent fromJSON(JSONObject json) {
        try{
            int idAgent = json.getInt(RequetesJSON.Attributs.AgentAttr.ID_AGENT);
            PositionAgent position = PositionAgent.fromJSON(json.getJSONObject(RequetesJSON.Attributs.AgentAttr.POSITION));
            String couleur = json.getString(RequetesJSON.Attributs.AgentAttr.COULEUR);
        return new EtatAgent(idAgent, position, couleur);
        } catch (Exception e) {
            System.out.println("Error parsing JSON to EtatPacmanGame: " + e.getMessage());
            return null;
        }
    }

    /**
     * Convertit l'état de l'agent en une chaîne JSON
     * @return la chaîne JSON représentant l'état de l'agent
     */
    @Override
    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put(RequetesJSON.Attributs.AgentAttr.ID_AGENT, this.idAgent);
        json.put(RequetesJSON.Attributs.AgentAttr.POSITION, this.position.toJSON());
        json.put(RequetesJSON.Attributs.AgentAttr.COULEUR, this.couleur);
        return json;
    }

    /**
     * Convertit une partie de l'état de l'agent en une chaîne JSON (id et position uniquement)
     * @return la chaîne JSON représentant une partie de l'état de l'agent
     */
    @Override
    public JSONObject toPartialJSON() {
        JSONObject json = new JSONObject();
        json.put(RequetesJSON.Attributs.AgentAttr.ID_AGENT, this.idAgent);
        json.put(RequetesJSON.Attributs.AgentAttr.POSITION, this.position.toJSON());
        return json;
    }


    /**
     * Met à jour l'état de l'agent à partir d'une chaîne JSON partielle (id et position uniquement)
     * @param json la chaîne JSON représentant une partie de l'état de l'agent
     */
    @Override
    public void updateFromPartialJSON(JSONObject json) {
        try{
            Integer idjson = json.getInt(RequetesJSON.Attributs.AgentAttr.ID_AGENT);
            if ((idjson == this.idAgent) && json.has(RequetesJSON.Attributs.AgentAttr.POSITION)) {
                this.position = PositionAgent.fromJSON(json.getJSONObject(RequetesJSON.Attributs.AgentAttr.POSITION));
            }
        }catch (Exception e) {
            System.out.println("Erreur de mise à jour de EtatAgent depuis JSON partiel: " + e.getMessage());
        }
    }


}
