import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {

 private Player mapPlayer(ResultSet rs, Team team) throws SQLException {
  Player p = new Player();
  p.setId(rs.getInt("id"));
  p.setName(rs.getString("name"));
  p.setAge(rs.getInt("age"));
  p.setPosition(Player.PlayerPositionEnum.valueOf(rs.getString("position")));
  p.setTeam(team);

  return p;
 }

    //a) findTeamById

 public Team findTeamById(Integer id) {
  String teamSql = "SELECT * FROM team WHERE id = ?";

  String playerSql = "SELECT * FROM player WHERE id_team = ?";

  try (Connection con = DBConnection.getDBConnection()) {

   PreparedStatement teamStmt = con.prepareStatement(teamSql);
   teamStmt.setInt(1, id);
   ResultSet tr = teamStmt.executeQuery();

   if (!tr.next()) return null;

   Team team = new Team();
   team.setId(tr.getInt("id"));
   team.setName(tr.getString("name"));
   team.setContinent(Team.ContinentEnum.valueOf(tr.getString("continent")));

   PreparedStatement playerStmt = con.prepareStatement(playerSql);
   playerStmt.setInt(1, id);
    ResultSet pr = playerStmt.executeQuery();

   List<Player> players = new ArrayList<>();
   while (pr.next()) {
    players.add(mapPlayer(pr, team));
   }

   team.setPlayer(players);
   return team;

  } catch (Exception e) {
   throw new RuntimeException(e);
  }
 }


    //b) findPlayers
 public List<Player> findPlayers(int page, int size) {
  String sql = "SELECT * FROM player ORDER BY id LIMIT ? OFFSET ?";
  int offset = (page - 1) * size;

  try (Connection con = DBConnection.getDBConnection();
       PreparedStatement ps = con.prepareStatement(sql)) {

   ps.setInt(1, size);
   ps.setInt(2, offset);

   ResultSet rs = ps.executeQuery();
   List<Player> players = new ArrayList<>();

   while (rs.next()) {
    players.add(mapPlayer(rs, null));
   }
   return players;

  } catch (Exception e) {
   throw new RuntimeException(e);
  }
 }

    //c) createPlayers

 public List<Player> createPlayers(List<Player> newPlayers) {
  String checkSql = "SELECT 1 FROM player WHERE name = ?";
  String insertSql = "INSERT INTO player(name, age, position, id_team) VALUES (?, ?, ?, NULL)";

  try (Connection con = DBConnection.getDBConnection()) {
   con.setAutoCommit(false);

   for (Player p : newPlayers) {

    PreparedStatement check = con.prepareStatement(checkSql);
    check.setString(1, p.getName());
    if (check.executeQuery().next()) {
     con.rollback();
     throw new RuntimeException("Player already exists: " + p.getName());
    }


    PreparedStatement insert = con.prepareStatement(insertSql);
    insert.setString(1, p.getName());
    insert.setInt(2, p.getAge());
    insert.setString(3, p.getPosition().name());
    insert.executeUpdate();
   }

   con.commit();
   return newPlayers;

  } catch (Exception e) {
   throw new RuntimeException(e);
  }
 }


    //d) saveTeam

 public Team saveTeam(Team team) {
  try (Connection con = DBConnection.getDBConnection()) {
   con.setAutoCommit(false);

   if (team.getId() == null) {
    PreparedStatement insertTeam =
            con.prepareStatement(
                    "INSERT INTO team(name, continent) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
    insertTeam.setString(1, team.getName());
    insertTeam.setString(2, team.getContinent().name());
    insertTeam.executeUpdate();

    ResultSet keys = insertTeam.getGeneratedKeys();
    if (keys.next()) team.setId(keys.getInt(1));
   } else {
    PreparedStatement updateTeam =
            con.prepareStatement("UPDATE team SET name = ?, continent = ? WHERE id = ?");
    updateTeam.setString(1, team.getName());
    updateTeam.setString(2, team.getContinent().name());
    updateTeam.setInt(3, team.getId());
    updateTeam.executeUpdate();


    PreparedStatement clearPlayers =
            con.prepareStatement("UPDATE player SET id_team = NULL WHERE id_team = ?");
    clearPlayers.setInt(1, team.getId());
    clearPlayers.executeUpdate();
   }

   for (Player p : team.getPlayer()) {
    PreparedStatement attach =
            con.prepareStatement("UPDATE player SET id_team = ? WHERE id = ?");
    attach.setInt(1, team.getId());
    attach.setInt(2, p.getId());
    attach.executeUpdate();
   }

   con.commit();
   return team;

  } catch (Exception e) {
   throw new RuntimeException(e);
  }
 }

    //e) findTeamsByPlayerName

 public List<Team> findTeamsByPlayerName(String playerName) {
  String sql = """
            SELECT DISTINCT t.*
            FROM team t
            JOIN player p ON p.id_team = t.id
            WHERE LOWER(p.name) LIKE LOWER(?)
        """;

  try (Connection con = DBConnection.getDBConnection();
       PreparedStatement ps = con.prepareStatement(sql)) {

   ps.setString(1, "%" + playerName + "%");
   ResultSet rs = ps.executeQuery();

   List<Team> teams = new ArrayList<>();
   while (rs.next()) {
    Team t = new Team();
    t.setId(rs.getInt("id"));
    t.setName(rs.getString("name"));
    t.setContinent(Team.ContinentEnum.valueOf(rs.getString("continent")));
    teams.add(t);
   }
   return teams;

  } catch (Exception e) {
   throw new RuntimeException(e);
  }
 }


    //f) findPlayersByCriteria

 public List<Player> findPlayersByCriteria(
         String playerName,
         Player.PlayerPositionEnum position,
         String teamName,
         Team.ContinentEnum continent,
         int page,
         int size
 ) {

  StringBuilder sql = new StringBuilder("""
            SELECT p.*, t.id AS team_id, t.name AS team_name, t.continent
            FROM player p
            JOIN team t ON p.id_team = t.id
            WHERE 1=1
        """);
  List<Object> params = new ArrayList<>();

  if (playerName != null) {
   sql.append(" AND LOWER(p.name) LIKE LOWER(?)");
   params.add("%" + playerName + "%");
  }
  if (position != null) {
   sql.append(" AND p.position = ?");
   params.add(position.name());
  }
  if (teamName != null) {
   sql.append(" AND t.name LIKE ?");
   params.add("%" + teamName + "%");
  }
  if (continent != null) {
   sql.append(" AND t.continent = ?");
   params.add(continent.name());
  }

  sql.append(" ORDER BY p.id LIMIT ? OFFSET ?");
  params.add(size);
  params.add((page - 1) * size);

  try (Connection con = DBConnection.getDBConnection();
       PreparedStatement ps = con.prepareStatement(sql.toString())) {

   for (int i = 0; i < params.size(); i++) {
    ps.setObject(i + 1, params.get(i));
   }

   ResultSet rs = ps.executeQuery();
   List<Player> players = new ArrayList<>();

   while (rs.next()) {
    Team t = new Team();
    t.setId(rs.getInt("team_id"));
    t.setName(rs.getString("team_name"));
    t.setContinent(Team.ContinentEnum.valueOf(rs.getString("continent")));

    players.add(mapPlayer(rs, t));
   }
   return players;

  } catch (Exception e) {
   throw new RuntimeException(e);
  }
 }
}

