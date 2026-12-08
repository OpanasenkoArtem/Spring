INSERT INTO tenders(title,description,owner_name,budget,deadline,status) VALUES
('Закупівля ноутбуків для університету','Потрібно 50 ноутбуків, гарантія від 2 років.','ФІОТ',1500000,CURRENT_DATE+20,'ACTIVE'),
('Ремонт даху гуртожитку','Капітальний ремонт даху.','Адміністрація гуртожитку',800000,CURRENT_DATE+10,'ACTIVE'),
('Розроблення мобільного застосунку','Застосунок для розкладу занять.','Студентська рада',300000,CURRENT_DATE+30,'ACTIVE'),
('Постачання канцелярії (завершений)','Папір, ручки, маркери.','Деканат',50000,CURRENT_DATE-5,'ACTIVE');
INSERT INTO proposals(tender_id,bidder_name,amount,message,reference_code) VALUES
(1,'ТОВ «Техно»',1400000,'Доставка включена','REF-1'),
(1,'ФОП Коваль',1450000,NULL,'REF-2'),
(2,'БудСервіс',750000,NULL,'REF-3');
