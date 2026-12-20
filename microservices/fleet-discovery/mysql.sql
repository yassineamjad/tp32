create database if not exists fleet_clients;
create database if not exists fleet_cars;
grant all on fleet_clients.* to 'fleet'@'%';
grant all on fleet_cars.* to 'fleet'@'%';
