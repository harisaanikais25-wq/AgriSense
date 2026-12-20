BEGIN;
SET LOCAL TIME ZONE 'Asia/Kolkata';
INSERT INTO fpos(id,name,location) VALUES (1,'Belagavi Growers Collective (Demo)','Belagavi') ON CONFLICT DO NOTHING;
INSERT INTO users(id,name,email,role,fpo_id) VALUES
(1,'Demo FPO Coordinator','fpo@example.invalid','FPO',1),
(2,'Demo Farmer Asha','asha@example.invalid','FARMER',1),
(3,'Demo Farmer Ravi','ravi@example.invalid','FARMER',1),
(4,'Demo Farmer Meera','meera@example.invalid','FARMER',1),
(5,'Demo Farmer Arjun','arjun@example.invalid','FARMER',1),
(6,'Demo Farmer Kavya','kavya@example.invalid','FARMER',1) ON CONFLICT DO NOTHING;
INSERT INTO farmers(id,user_id,fpo_id,name,location) VALUES (1,2,1,'Asha (Fictional)','Athani'),(2,3,1,'Ravi (Fictional)','Savadatti'),(3,4,1,'Meera (Fictional)','Gokak'),(4,5,1,'Arjun (Fictional)','Chikodi'),(5,6,1,'Kavya (Fictional)','Ramdurg') ON CONFLICT DO NOTHING;
INSERT INTO farms(id,farmer_id,name,location) VALUES (1,1,'Athani Demo Farm','Athani'),(2,2,'Savadatti Demo Farm','Savadatti'),(3,3,'Gokak Demo Farm','Gokak'),(4,4,'Chikodi Demo Farm','Chikodi'),(5,5,'Ramdurg Demo Farm','Ramdurg') ON CONFLICT DO NOTHING;
INSERT INTO crops(id,name) VALUES (1,'Sugarcane'),(2,'Onion'),(3,'Maize') ON CONFLICT DO NOTHING;
INSERT INTO kc_references(crop_id,stage,coefficient,source) VALUES
(1,'INITIAL',0.4,'FAO 56 Table 12; standard conditions'),(1,'DEVELOPMENT',0.825,'Demo midpoint of initial and mid Kc'),(1,'MID',1.25,'FAO 56 Table 12; standard conditions'),(1,'LATE',0.75,'FAO 56 Table 12; late/end approximation'),
(2,'INITIAL',0.7,'FAO 56 Table 12; dry onion'),(2,'DEVELOPMENT',0.875,'Demo midpoint of initial and mid Kc'),(2,'MID',1.05,'FAO 56 Table 12; dry onion'),(2,'LATE',0.75,'FAO 56 Table 12; dry onion late/end approximation'),
(3,'INITIAL',0.3,'FAO 56 Table 12; field maize'),(3,'DEVELOPMENT',0.75,'Demo midpoint of initial and mid Kc'),(3,'MID',1.2,'FAO 56 Table 12; field maize'),(3,'LATE',0.6,'FAO 56 Table 12; field maize late/end approximation') ON CONFLICT DO NOTHING;
INSERT INTO plots(id,farm_id,name,location,area_hectares,latitude,longitude,soil_type,irrigation_method) VALUES
(1,1,'North Sugarcane','Athani',1.8,16.73,75.06,'Black clay','DRIP'),(2,1,'East Onion','Athani',0.7,16.74,75.07,'Loam','DRIP'),
(3,2,'River Maize','Savadatti',1.2,15.79,75.12,'Red loam','SPRINKLER'),(4,2,'South Sugarcane','Savadatti',2.1,15.78,75.11,'Black clay','FLOOD'),
(5,3,'Hill Onion','Gokak',0.9,16.17,74.82,'Loam','DRIP'),(6,3,'West Maize','Gokak',1.4,16.18,74.83,'Red loam','SPRINKLER'),
(7,4,'Cane Demo','Chikodi',2.4,16.43,74.59,'Black clay','DRIP'),(8,5,'Market Onion','Ramdurg',1.1,15.95,75.29,'Loam','FLOOD') ON CONFLICT DO NOTHING;
INSERT INTO crop_cycles(id,plot_id,crop_id,stage,planted_on,active) VALUES
(1,1,1,'MID',current_date-100,true),(2,2,2,'DEVELOPMENT',current_date-35,true),(3,3,3,'MID',current_date-65,true),(4,4,1,'INITIAL',current_date-12,true),(5,5,2,'LATE',current_date-92,true),(6,6,3,'DEVELOPMENT',current_date-28,true),(7,7,1,'MID',current_date-110,true),(8,8,2,'MID',current_date-65,true) ON CONFLICT DO NOTHING;
INSERT INTO soil_profiles(id,plot_id,lower_moisture,upper_moisture) SELECT id,id,CASE WHEN soil_type='Black clay' THEN 24 ELSE 20 END, CASE WHEN soil_type='Black clay' THEN 37 ELSE 32 END FROM plots WHERE id<=8 ON CONFLICT DO NOTHING;
INSERT INTO sensor_readings(id,plot_id,moisture,temperature,ph,source,observed_at)
SELECT p.id*100+d,p.id,ROUND((16+(p.id%4)*5+d*0.7+sin(d)*2)::numeric,1),26+p.id%4+d*0.1,6.5+(p.id%3)*0.3,'SIMULATED',now()-((6-d)*interval '1 day')-interval '1 hour' FROM plots p CROSS JOIN generate_series(0,6) d WHERE p.id<=8 ON CONFLICT DO NOTHING;
INSERT INTO weather_records(id,plot_id,weather_date,fetched_at,temperature,rainfall,et0,current_temperature,current_precipitation,source)
SELECT p.id*100+d+10,p.id,current_date+d,now(),27+p.id%3,CASE WHEN d=1 AND p.id%3=0 THEN 12 ELSE 0.5 END,4.2,26.5,0,'DEMO' FROM plots p CROSS JOIN generate_series(-2,3) d WHERE p.id<=8 ON CONFLICT DO NOTHING;
INSERT INTO irrigation_events(id,plot_id,volume_litres,notes,occurred_at) SELECT id,id,12000*area_hectares,'Fictional demo irrigation event',now()-interval '2 days' FROM plots WHERE id<=8 ON CONFLICT DO NOTHING;
SELECT setval(pg_get_serial_sequence('fpos','id'),GREATEST(1,(SELECT max(id) FROM fpos)));
SELECT setval(pg_get_serial_sequence('users','id'),GREATEST(1,(SELECT max(id) FROM users)));
SELECT setval(pg_get_serial_sequence('farmers','id'),GREATEST(1,(SELECT max(id) FROM farmers)));
SELECT setval(pg_get_serial_sequence('farms','id'),GREATEST(1,(SELECT max(id) FROM farms)));
SELECT setval(pg_get_serial_sequence('crops','id'),GREATEST(1,(SELECT max(id) FROM crops)));
SELECT setval(pg_get_serial_sequence('plots','id'),GREATEST(1,(SELECT max(id) FROM plots)));
SELECT setval(pg_get_serial_sequence('crop_cycles','id'),GREATEST(1,(SELECT max(id) FROM crop_cycles)));
SELECT setval(pg_get_serial_sequence('soil_profiles','id'),GREATEST(1,(SELECT max(id) FROM soil_profiles)));
SELECT setval(pg_get_serial_sequence('sensor_readings','id'),GREATEST(1,(SELECT max(id) FROM sensor_readings)));
SELECT setval(pg_get_serial_sequence('weather_records','id'),GREATEST(1,(SELECT max(id) FROM weather_records)));
SELECT setval(pg_get_serial_sequence('irrigation_events','id'),GREATEST(1,(SELECT max(id) FROM irrigation_events)));
COMMIT;
