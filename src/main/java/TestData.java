import java.util.List;

public class TestData {

    public static void main(String[] args) {
        DataRetriever dr = new DataRetriever();

        // a)
        Team realMadrid = dr.findTeamById(1);
        System.out.println("Test a) Team id=1 : " + realMadrid.getName());
        System.out.println("Joueurs :");
        for (Player p : realMadrid.getPlayer()) {
            System.out.println("- " + p.getName());
        }

        //b)
        Team interMiami = dr.findTeamById(5);
        System.out.println("\nTest b) Team id=5 : " + interMiami.getName());
        System.out.println("Joueurs : " + interMiami.getPlayer().size()); // Devrait être 0

        // =c)
        List<Player> page1Players = dr.findPlayers(1, 2);
        System.out.println("\nTest c) page=1, size=2");
        for (Player p : page1Players) {
            System.out.println("- " + p.getName());
        }

        // d)
        List<Player> page3Players = dr.findPlayers(3, 5);
        System.out.println("\nTest d) page=3, size=5, taille=" + page3Players.size());

        // e)
        List<Team> teamsWithAn = dr.findTeamsByPlayerName("an");
        System.out.println("\nTest e) Teams contenant 'an' dans nom des joueurs :");
        for (Team t : teamsWithAn) {
            System.out.println("- " + t.getName());
        }

        // f
        List<Player> filteredPlayers = dr.findPlayersByCriteria(
                "ud",
                Player.PlayerPositionEnum.MIDF,
                "Madrid",
                Team.ContinentEnum.EUROPA,
                1,
                10
        );
        System.out.println("\nTest f) Filtrage avancé");
        for (Player p : filteredPlayers) {
            System.out.println("- " + p.getName());
        }

        // g)
        try {
            List<Player> newPlayersG = List.of(
                    new Player(6, "Jude Bellingham", 23, Player.PlayerPositionEnum.STR, null),
                    new Player(7, "Pedri", 24, Player.PlayerPositionEnum.MIDF, null)
            );
            dr.createPlayers(newPlayersG);
            System.out.println("Test g) FAIL : exception attendue");
        } catch (RuntimeException e) {
            System.out.println("Test g) PASS : exception levée -> " + e.getMessage());
        }

        // h)
        try {
            List<Player> newPlayersH = List.of(
                    new Player(6, "Vini", 25, Player.PlayerPositionEnum.STR, null),
                    new Player(7, "Pedri", 24, Player.PlayerPositionEnum.MIDF, null)
            );
            List<Player> created = dr.createPlayers(newPlayersH);
            System.out.println("\nTest h) Players créés :");
            for (Player p : created) {
                System.out.println("- " + p.getName());
            }
        } catch (RuntimeException e) {
            System.out.println("Test h) FAIL : " + e.getMessage());
        }

        // i)
        Player newPlayer = new Player(6, "Vini", 25, Player.PlayerPositionEnum.STR, null);
        realMadrid.getPlayer().add(newPlayer);
        Team updatedTeam = dr.saveTeam(realMadrid);
        System.out.println("\nTest i) Real Madrid après ajout Vini :");
        for (Player p : updatedTeam.getPlayer()) {
            System.out.println("- " + p.getName());
        }

        // j)
        Team barca = dr.findTeamById(2);
        barca.setPlayer(List.of()); // Liste vide = supprimer tous les joueurs
        Team updatedBarca = dr.saveTeam(barca);
        System.out.println("\nTest j) FC Barcelone après suppression joueurs, taille=" +
                updatedBarca.getPlayer().size());
    }
}
