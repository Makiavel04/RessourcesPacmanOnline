package pacman.online.commun.moteur;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONObject;

import pacman.online.commun.dto.PartialJSON;
import pacman.online.commun.dto.RequetesJSON;
import pacman.online.commun.dto.TransformableJSON;



public class Maze implements Serializable, Cloneable, TransformableJSON, PartialJSON {

	private static final long serialVersionUID = 1L;
	/**
	 * Les differentes directions possibles pour les actions et les orientations des
	 * agents
	 */
	public static int NORTH = 0;
	public static int SOUTH = 1;
	public static int EAST = 2;
	public static int WEST = 3;
	public static int STOP = 4;

	private int size_x;
	private int size_y;

	/**
	 * Les elements du labyrinthe
	 */
	private boolean walls[][];
	private boolean food[][];
	private boolean capsules[][];

	/** Position initiale pacmans */
	private ArrayList<PositionAgent> pacman_start;
	/** Position initiale fantômes */
	private ArrayList<PositionAgent> ghosts_start;

	/** État courant des pacmans */
	private HashMap<Integer, EtatAgent> etats_pacman;
	/** État courant des fantômes */
	private HashMap<Integer, EtatAgent> etats_ghosts;

	public Maze(String filename) throws Exception {
		try {
			System.out.println("Layout file is " + filename);
			// Lecture du fichier pour determiner la taille du labyrinthe
			InputStream ips = new FileInputStream(filename);
			InputStreamReader ipsr = new InputStreamReader(ips);
			BufferedReader br = new BufferedReader(ipsr);
			String ligne;
			int nbX = 0;
			int nbY = 0;
			while ((ligne = br.readLine()) != null) {
				ligne = ligne.trim();
				if (nbX == 0) {
					nbX = ligne.length();
				} else if (nbX != ligne.length()) {
					ips.close();
					br.close();
					throw new Exception("Wrong Input Format: all lines must have the same size");
				}
				nbY++;
			}
			br.close();
			System.out.println("### Size of maze is " + nbX + ";" + nbY);

			// Initialisation du labyrinthe
			size_x = nbX;
			size_y = nbY;
			walls = new boolean[size_x][size_y];
			food = new boolean[size_x][size_y];
			capsules = new boolean[size_x][size_y];

			pacman_start = new ArrayList<>();
			ghosts_start = new ArrayList<>();
			etats_pacman = new HashMap<>();
			etats_ghosts = new HashMap<>();

			// Lecture du fichier pour mettre a jour le labyrinthe
			ips = new FileInputStream(filename);
			ipsr = new InputStreamReader(ips);
			br = new BufferedReader(ipsr);
			int y = 0;
			while ((ligne = br.readLine()) != null) {
				ligne = ligne.trim();

				for (int x = 0; x < ligne.length(); x++) {
					if (ligne.charAt(x) == '%')
						walls[x][y] = true;
					else
						walls[x][y] = false;
					if (ligne.charAt(x) == '.')
						food[x][y] = true;
					else
						food[x][y] = false;
					if (ligne.charAt(x) == 'o')
						capsules[x][y] = true;
					else
						capsules[x][y] = false;
					if (ligne.charAt(x) == 'P') {
						pacman_start.add(new PositionAgent(x, y, Maze.NORTH));
					}
					if (ligne.charAt(x) == 'G') {
						ghosts_start.add(new PositionAgent(x, y, Maze.NORTH));
					}
				}
				y++;
			}
			br.close();

			if (pacman_start.size() == 0)
				throw new Exception("Wrong input format: must specify a Pacman start");

			// On verifie que le labyrinthe est clos
			for (int x = 0; x < size_x; x++)
				if (!walls[x][0])
					throw new Exception("Wrong input format: the maze must be closed");
			for (int x = 0; x < size_x; x++)
				if (!walls[x][size_y - 1])
					throw new Exception("Wrong input format: the maze must be closed");
			for (y = 0; y < size_y; y++)
				if (!walls[0][y])
					throw new Exception("Wrong input format: the maze must be closed");
			for (y = 0; y < size_y; y++)
				if (!walls[size_x - 1][y])
					throw new Exception("Wrong input format: the maze must be closed");
			System.out.println("### Maze loaded.");

		} catch (Exception e) {
			e.printStackTrace();
			throw new Exception("Probleme a la lecture du fichier: " + e.getMessage());
		}
	}

	private Maze(int s_x, int s_y, boolean[][] walls, boolean[][] food, boolean[][] capsules, ArrayList<EtatAgent> pacman_start, ArrayList<EtatAgent> ghosts_start) {
		this.size_x = s_x;
		this.size_y = s_y;
		this.walls = walls;
		this.food = food;
		this.capsules = capsules;

		this.etats_pacman = new HashMap<>();
		this.pacman_start = new ArrayList<>();
		for(EtatAgent ea : pacman_start) {
			this.etats_pacman.put(ea.getIdAgent(), ea);
			this.pacman_start.add(ea.getPosition());
		}

		this.etats_ghosts = new HashMap<>();
		this.ghosts_start = new ArrayList<>();
		for(EtatAgent ea : ghosts_start) {
			this.etats_ghosts.put(ea.getIdAgent(), ea);
			this.ghosts_start.add(ea.getPosition());
		}
	}

	/**
	 * Renvoie la taille X du labyrtinhe
	 */
	public int getSizeX() {
		return (size_x);
	}

	/**
	 * Renvoie la taille Y du labyrinthe
	 */
	public int getSizeY() {
		return (size_y);
	}

	/**
	 * Permet de savoir si il y a un mur
	 */
	public boolean isWall(int x, int y) {
		assert ((x >= 0) && (x < size_x));
		assert ((y >= 0) && (y < size_y));
		return (walls[x][y]);
	}

	/**
	 * Permet de savoir si il y a de la nourriture
	 */
	public boolean isFood(int x, int y) {
		assert ((x >= 0) && (x < size_x));
		assert ((y >= 0) && (y < size_y));
		return (food[x][y]);
	}

	public void setFood(int x, int y, boolean b) {
		food[x][y] = b;
	}

	public boolean hasFoodLeft(){
		for(int i=0;i<size_x;i++){
			for(int j=0;j<size_y;j++){
				if(this.isFood(i,j) || this.isCapsule(i,j)){
					return true;
				}
			}
		}
		return false;
	}
	

	/**
	 * Permet de savoir si il y a une capsule
	 */
	public boolean isCapsule(int x, int y) {
		assert ((x >= 0) && (x < size_x));
		assert ((y >= 0) && (y < size_y));
		return (capsules[x][y]);
	}

	public void setCapsule(int x, int y, boolean b) {
		capsules[x][y] = b;
	}
	

	/**
	 * Renvoie le nombre de pacmans
	 * 
	 * @return
	 */
	public int getInitNumberOfPacmans() {
		return (pacman_start.size());
	}

	/**
	 * Renvoie le nombre de fantomes
	 * 
	 * @return
	 */
	public int getInitNumberOfGhosts() {
		return (ghosts_start.size());
	}

	/**
	 * Renvoie les positions initiales des pacmans
	 * @return position initiale des pacmans
	 */
	public ArrayList<PositionAgent> getPacman_start() {
		return pacman_start;
	}

	/**
	 * Renvoie les positions initiales des fantomes
	 * @return position initiale des fantomes
	 */
	public ArrayList<PositionAgent> getGhosts_start() {
		return ghosts_start;
	}

	/**
	 * Renvoie les états des pacmans
	 * @return états des pacmans
	 */
	public ArrayList<EtatAgent> getEtat_pacmans() {
		return new ArrayList<>(this.etats_pacman.values());
	}

	/**
	 * Met à jour les états des pacmans avec les nouvelles positions
	 * @param pacmans
	 */
	public void setEtat_pacmans(ArrayList<EtatAgent> pacmans) {
		//Tout le monde a null, ceux non maj n'apparaissent pas dans le plateau
		for(EtatAgent ea : this.etats_pacman.values()) {
			ea.setPosition(null);
		}

		//MAJ position des agents présents
		for(int i=0; i<pacmans.size(); i++) {
			EtatAgent ea = pacmans.get(i);
			this.etats_pacman.put(ea.getIdAgent(), ea);
		}
	}

	/**
	 * Renvoie les états des fantomes
	 * @return états des fantomes
	 */
	public ArrayList<EtatAgent> getEtat_ghosts() {
		return new ArrayList<>(this.etats_ghosts.values());
	}

	/**
	 * Met à jour les états des fantomes avec les nouvelles positions
	 * @param ghosts
	 */
	public void setEtat_ghosts(ArrayList<EtatAgent> ghosts) {
		
		//Tout le monde a null, ceux non maj n'apparaissent pas dans le plateau
		for(EtatAgent ea : this.etats_ghosts.values()) {
			ea.setPosition(null);
		}

		//MAJ position des agents présents
		for(int i=0; i<ghosts.size(); i++) {
			EtatAgent ea = ghosts.get(i);
			this.etats_ghosts.put(ea.getIdAgent(), ea);
		}
}

	public String toString() {
		String s = "Maze\n";
		s += plateauToString();
		s += "\nPosition agents fantom :";
		for (EtatAgent ea : this.etats_ghosts.values()) {
			s += ea.getPosition() + " ";
		}
		s += "\nPosition agents pacman :";
		for (EtatAgent ea : this.etats_pacman.values()) {
			s += ea.getPosition() + " ";
		}
		return s;
	}

	public String plateauToString() {
		String s = "";
		for (int i = 0; i < size_x; i++) {
			for (int j = 0; j < size_y; j++) {
				if (walls[i][j])
					s += "X";
				else if (food[i][j])
					s += "f";
				else if (capsules[i][j])
					s += "c";
				else
					s += " ";
			}
			s += "\n";
		}
		return s;
	}


	@Override
	public Object clone() throws CloneNotSupportedException {
		return (Maze) super.clone();
	}

	// --- JSON ---
	public static Maze fromJSON(JSONObject json) {
		try{
			int size_x = json.getInt(RequetesJSON.Attributs.PlateauAttr.SIZE_X);
			int size_y = json.getInt(RequetesJSON.Attributs.PlateauAttr.SIZE_Y);

			boolean[][] walls = new boolean[size_x][size_y];
			JSONArray jsonWalls = json.getJSONArray(RequetesJSON.Attributs.PlateauAttr.WALLS);
			for (int i = 0; i < size_x; i++) {
				for (int j = 0; j < size_y; j++) {
					walls[i][j] = jsonWalls.getJSONArray(i).getBoolean(j);
				}
			}

			boolean[][] food = new boolean[size_x][size_y];
			JSONArray jsonFood = json.getJSONArray(RequetesJSON.Attributs.PlateauAttr.FOOD);
			for (int i = 0; i < size_x; i++) {
				for (int j = 0; j < size_y; j++) {
					food[i][j] = jsonFood.getJSONArray(i).getBoolean(j);
				}
			}

			boolean[][] capsules = new boolean[size_x][size_y];
			JSONArray jsonCapsules = json.getJSONArray(RequetesJSON.Attributs.PlateauAttr.CAPSULES);
			for (int i = 0; i < size_x; i++) {
				for (int j = 0; j < size_y; j++) {
					capsules[i][j] = jsonCapsules.getJSONArray(i).getBoolean(j);
				}
			}

			ArrayList<EtatAgent> pacman_start = new ArrayList<>();
			JSONArray jsonPacmanPos = json.getJSONArray(RequetesJSON.Attributs.PlateauAttr.ETATS_PACMANS);
	        for (int i = 0; i < jsonPacmanPos.length(); i++) {
	            pacman_start.add(EtatAgent.fromJSON(jsonPacmanPos.getJSONObject(i)));
	        }

	        ArrayList<EtatAgent> ghosts_start = new ArrayList<>();
			JSONArray jsonGhostsPos = json.getJSONArray(RequetesJSON.Attributs.PlateauAttr.ETATS_FANTOMES);
	        for (int i = 0; i < jsonGhostsPos.length(); i++) {
	            ghosts_start.add(EtatAgent.fromJSON(jsonGhostsPos.getJSONObject(i)));
			}

			return new Maze(size_x, size_y, walls, food, capsules, pacman_start, ghosts_start);
		}catch(Exception e){
			System.out.println("Error parsing JSON to Maze: " + e.getMessage());
			return null;
		}
	}

	@Override
	public JSONObject toJSON() {
		JSONObject json = new JSONObject();

		json.put(RequetesJSON.Attributs.PlateauAttr.SIZE_X, this.size_x);
		json.put(RequetesJSON.Attributs.PlateauAttr.SIZE_Y, this.size_y);

		JSONArray jsonWalls = new JSONArray(this.walls);
		json.put(RequetesJSON.Attributs.PlateauAttr.WALLS, jsonWalls);

		JSONArray jsonFood = new JSONArray(this.food);
		json.put(RequetesJSON.Attributs.PlateauAttr.FOOD, jsonFood);

		JSONArray jsonCapsules = new JSONArray(this.capsules);
		json.put(RequetesJSON.Attributs.PlateauAttr.CAPSULES, jsonCapsules);


		JSONArray jsonPacmanPos = new JSONArray();
        for (EtatAgent ea : this.etats_pacman.values()) {
            JSONObject posJson = ea.toJSON();
            jsonPacmanPos.put(posJson);
        }
		json.put(RequetesJSON.Attributs.PlateauAttr.ETATS_PACMANS, jsonPacmanPos);

        JSONArray jsonGhostsPos = new JSONArray();
        for (EtatAgent ea : this.etats_ghosts.values()) {
            JSONObject posJson = ea.toJSON();
            jsonGhostsPos.put(posJson);
        }
		json.put(RequetesJSON.Attributs.PlateauAttr.ETATS_FANTOMES, jsonGhostsPos);

		return json;
	}
	

	@Override
	public JSONObject toPartialJSON() {	
		JSONObject json = new JSONObject();

		JSONArray jsonGums = new JSONArray(this.food);
		json.put(RequetesJSON.Attributs.PlateauAttr.FOOD, jsonGums);

		JSONArray jsonCapsules = new JSONArray(this.capsules);
		json.put(RequetesJSON.Attributs.PlateauAttr.CAPSULES, jsonCapsules);
		
		JSONArray jsonPacmanPos = new JSONArray();
		for (EtatAgent ea : this.etats_pacman.values()) {
			if(ea.getPosition() != null) {//Si position null, agent n'est pas présent sur le plateau, on ne l'envoie pas
				JSONObject posJson = ea.toPartialJSON();
				jsonPacmanPos.put(posJson);
			}
		}
		json.put(RequetesJSON.Attributs.PlateauAttr.ETATS_PACMANS, jsonPacmanPos);

		JSONArray jsonGhostsPos = new JSONArray();
		for (EtatAgent ea : this.etats_ghosts.values()) {
			if(ea.getPosition() != null) {//Si position null, agent n'est pas présent sur le plateau, on ne l'envoie pas
				JSONObject posJson = ea.toPartialJSON();
				jsonGhostsPos.put(posJson);
			}
		}
		json.put(RequetesJSON.Attributs.PlateauAttr.ETATS_FANTOMES, jsonGhostsPos);


		return json;
	}

	@Override
	public void updateFromPartialJSON(JSONObject json) {
		if(json.has(RequetesJSON.Attributs.PlateauAttr.FOOD)) {
			JSONArray jsonFood = json.getJSONArray(RequetesJSON.Attributs.PlateauAttr.FOOD);
			for (int i = 0; i < size_x; i++) {	
				for (int j = 0; j < size_y; j++) {
					this.food[i][j] = jsonFood.getJSONArray(i).getBoolean(j);
				}
			}
		}

		if(json.has(RequetesJSON.Attributs.PlateauAttr.CAPSULES)) {
			JSONArray jsonCapsules = json.getJSONArray(RequetesJSON.Attributs.PlateauAttr.CAPSULES);
			for (int i = 0; i < size_x; i++) {	
				for (int j = 0; j < size_y; j++) {
					this.capsules[i][j] = jsonCapsules.getJSONArray(i).getBoolean(j);
				}
			}
		}

		if(json.has(RequetesJSON.Attributs.PlateauAttr.ETATS_PACMANS)) {
			for(EtatAgent ea : this.etats_pacman.values()) {//A null, car si pas maj = pas présent sur le plateau
				ea.setPosition(null);
			}
			JSONArray jsonPacmanPos = json.getJSONArray(RequetesJSON.Attributs.PlateauAttr.ETATS_PACMANS);
			for (int i = 0; i < jsonPacmanPos.length(); i++) {
				Integer idAgent = jsonPacmanPos.getJSONObject(i).getInt(RequetesJSON.Attributs.AgentAttr.ID_AGENT);
				if(this.etats_pacman.containsKey(idAgent)) {
					this.etats_pacman.get(idAgent).updateFromPartialJSON(jsonPacmanPos.getJSONObject(i));
				}
			}
		}

		if(json.has(RequetesJSON.Attributs.PlateauAttr.ETATS_FANTOMES)) {
			for(EtatAgent ea : this.etats_ghosts.values()) {//A null, car si pas maj = pas présent sur le plateau
				ea.setPosition(null);
			}
			JSONArray jsonGhostsPos = json.getJSONArray(RequetesJSON.Attributs.PlateauAttr.ETATS_FANTOMES);
			for (int i = 0; i < jsonGhostsPos.length(); i++) {
				Integer idAgent = jsonGhostsPos.getJSONObject(i).getInt(RequetesJSON.Attributs.AgentAttr.ID_AGENT);
				if(this.etats_ghosts.containsKey(idAgent)) {
					this.etats_ghosts.get(idAgent).updateFromPartialJSON(jsonGhostsPos.getJSONObject(i));
				}
			}
		}
	}
}
