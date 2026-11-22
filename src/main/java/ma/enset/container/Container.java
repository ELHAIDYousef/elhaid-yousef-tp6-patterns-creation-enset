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

    public Container() {
    }

    public void addAgent(Agent a) {
        if (agents.containsKey(a.getName())) {
            throw new IllegalArgumentException("Un agent nommé " + a.getName() + " existe déjà");
        }
        agents.put(a.getName(), a);
    }

    public Agent removeAgent(String name) {
        Agent removed = agents.remove(name);
        if (removed == null) {
            throw new IllegalArgumentException("Agent introuvable : " + name);
        }
        return removed;
    }

    public Optional<Agent> findAgent(String name) {
        return Optional.ofNullable(agents.get(name));
    }

    public List<String> getAgentNames() {
        List<String> names = new ArrayList<>(agents.keySet());
        names.sort(null);
        return names;
    }

    public int size() {
        return agents.size();
    }

    public void clear() {
        agents.clear();
    }
}
