create type position_enum as enum ('GK', 'DEF', 'MIDF', 'STR');
create type continent_enum as enum ('AFRICA','EUROPA', 'ASIA','AMERICA');

create table player (
    id int constraint player_pk primary key,
    name varchar(255) not null,
    age int,
    position position_enum,
    id_team int,
    constraint fk_team foreign key (id_team) references Team(id)
);

create table team (
    id int constraint team_pk primary key,
    name varchar(255),
    continent continent_enum
);



