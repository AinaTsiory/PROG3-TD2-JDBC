create database mini_football_db;

create user mini_football_db_manager with password '123456' ;

grant connect on database mini_football_db to mini_football_db_manager;
grant create on database mini_football_db to mini_football_db_manager;

grant all privileges on database mini_football_db to mini_football_db_manager;