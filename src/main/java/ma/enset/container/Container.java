package ma.enset.container;

import ma.enset.model.Agent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 *
 * @author Yousef ELHAID
 */
public class Container {

    // Clé = nom de l'agent, valeur = agent
    private final Map<String, Agent> agents = new HashMap<>();

    // Singleton : l'instance est créée une seule fois, au chargement de la classe (bloc statique)
    private static final Container INSTANCE;

    static {
        INSTANCE = new Container();
        System.out.println("[Singleton] Instanciation du conteneur d'agents");
    }

    private Container() {
    }

    // Autre façon : créer l'instance au premier appel avec if (instance == null),
    // ce qui exige alors un getInstance() synchronized.
    public static Container getInstance() {
        return INSTANCE;
    }

    public synchronized void addAgent(Agent a) {
        if (agents.containsKey(a.getName())) {
            throw new IllegalArgumentException("Un agent nommé " + a.getName() + " existe déjà");
        }
        agents.put(a.getName(), a);
    }

    public synchronized Agent removeAgent(String name) {
        Agent removed = agents.remove(name);
        if (removed == null) {
            throw new IllegalArgumentException("Agent introuvable : " + name);
        }
        return removed;
    }

    public synchronized Optional<Agent> findAgent(String name) {
        return Optional.ofNullable(agents.get(name));
    }

    public synchronized List<String> getAgentNames() {
        List<String> names = new ArrayList<>(agents.keySet());
        names.sort(null);
        return names;
    }

    public synchronized int size() {
        return agents.size();
    }

    public synchronized void clear() {
        agents.clear();
    }
}
