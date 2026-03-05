create table if not exists ping (
  id serial primary key,
  message text not null
);

insert into ping(message) values ('db ready');