INSERT INTO tariffs(name,base_price,price_per_kg,urgency_coefficient,express,active) VALUES
 ('Обычная',250,35,1,false,true),('Экспресс',250,35,1.5,true,true);
INSERT INTO delivery_zones(name,description,surcharge,active) VALUES
 ('Центральная','Центральная часть Москвы (условная зона)',0,true),
 ('Стандартная','Основная городская территория (условная зона)',100,true),
 ('Удалённая','Удалённые районы Москвы (условная зона)',200,true);
INSERT INTO shipment_restrictions(name,description,active) VALUES
 ('Опасные грузы','Не принимаются взрывчатые, токсичные и легковоспламеняющиеся вещества.',true),
 ('Габариты','Для учебной системы: вес до 30 кг, каждая сторона до 150 см.',true),
 ('Запрещённые предметы','Не допускаются предметы, запрещённые к законному обороту.',true);
