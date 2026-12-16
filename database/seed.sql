-- Only in an isolated demo instance, after registering the demo administrator.
START TRANSACTION;
SET @owner = (SELECT a.user_id FROM bakery_admins a JOIN users u ON u.id=a.user_id
              WHERE u.email='demo-admin@example.com' AND u.is_active=1);
INSERT INTO bakeries(admin_id,name,phone,description)
VALUES (@owner,'La Miga','3001234567','Tortas artesanales de limón');
SET @bakery = LAST_INSERT_ID();
INSERT INTO categories(bakery_id,name) VALUES (@bakery,'Tortas');
SET @category = LAST_INSERT_ID();
INSERT INTO sizes(bakery_id,name,weight) VALUES (@bakery,'Familiar',540);
SET @size = LAST_INSERT_ID();
INSERT INTO ingredients(bakery_id,name,measurement_unit,stock) VALUES (@bakery,'Mezcla de limón','GRAMS',10000);
SET @ingredient = LAST_INSERT_ID();
INSERT INTO recipes(bakery_id,name,waste_percentage) VALUES (@bakery,'Bizcocho de limón',10);
SET @recipe = LAST_INSERT_ID();
INSERT INTO recipe_details(recipe_id,ingredient_id,quantity) VALUES (@recipe,@ingredient,600);
INSERT INTO products(bakery_id,category_id,name,description) VALUES (@bakery,@category,'Torta de limón','Con glaseado cítrico');
SET @product = LAST_INSERT_ID();
INSERT INTO product_variants(product_id,size_id,recipe_id,name,weight,units,price)
VALUES (@product,@size,@recipe,'Familiar',NULL,1,35000),(@product,NULL,@recipe,'Individual',90,1,8000);
INSERT INTO availability_slots(bakery_id,start_datetime,end_datetime)
VALUES (@bakery,NOW()+INTERVAL 24 HOUR,NOW()+INTERVAL 25 HOUR),
       (@bakery,NOW()+INTERVAL 48 HOUR,NOW()+INTERVAL 49 HOUR);
COMMIT;
