import java.util.List;

public class Team {
    private int id;
    private String name;
    private ContinentEnum continent;
    private List<Player> player;

    public Team() {}


    public enum ContinentEnum{ EUROPA , AFRICA ,AMERICA , ASIA}

    public Team(int id, String name, ContinentEnum continent, List<Player> player) {
        this.id = id;
        this.name = name;
        this.continent = continent;
        this.player = player;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ContinentEnum getContinent() {
        return continent;
    }

    public List<Player> getPlayer() {
        return player;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setPlayer(List<Player> player) {
        this.player = player;
    }

    public void setContinent(ContinentEnum continent) {
        this.continent = continent;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Team{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", continent=" + continent +
                ", player=" + player +
                '}';
    }

    public Integer getPlayerCount(){
        throw new RuntimeException("Not supported yet");
}
}
