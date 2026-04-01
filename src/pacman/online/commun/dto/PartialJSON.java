package pacman.online.commun.dto;

import org.json.JSONObject;

/** Interface pour les objets pouvant être convertis en JSON partiels */
public interface PartialJSON {

    /**
     * Convertit l'objet en un JSONObject partiel, contenant uniquement les données partielles
     * @return JSONObject partiel représentant l'objet
     */
    public JSONObject toPartialJSON();

    /**
     * Met à jour l'objet avec les données d'un JSONObject partiel
     * @param json JSONObject contenant les données de mise à jour
     */
    public void updateFromPartialJSON(JSONObject json);
    
}
