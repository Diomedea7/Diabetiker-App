// Curated foods. Patterns select USDA descriptions; the generated audit records the exact FDC id.
// GI is explicitly matched only where the form of the food is suitable. Empty = no GI assigned.
export const selections = [];
function add(category, rows) {
  for (const row of rows.trim().split('\n')) {
    const [nameDe,nameEn,pattern,portion,giSlug='',preparation='ready'] = row.split('|');
    selections.push({category,nameDe,nameEn,pattern,portionG:Number(portion),giSlug,preparation});
  }
}
add('fruit', `
Apfel, mit Schale, roh|Apple, skin on, raw|^Apples, raw, with skin.*$|150|apples|raw
Apfel, gekocht, ohne Schale|Apple, boiled, peeled|^Apples, raw, without skin, cooked, boiled$|150||prepared
Apfelmus, ungesüßt|Applesauce, unsweetened|^Applesauce, canned, unsweetened|125|applesauce
Aprikose, roh|Apricot, raw|^Apricots, raw$|100|apricots|raw
Aprikosen, getrocknet|Apricots, dried|^Apricots, dried, sulfured, uncooked$|30|dried-apricots
Avocado, roh|Avocado, raw|^Avocados, raw, all commercial varieties$|70||raw
Banane, roh|Banana, raw|^Bananas, raw$|120|banana|raw
Brombeeren, roh|Blackberries, raw|^Blackberries, raw$|125||raw
Heidelbeeren, roh|Blueberries, raw|^Blueberries, raw$|125|blueberries|raw
Süßkirschen, roh|Sweet cherries, raw|^Cherries, sweet, raw$|125|cherries|raw
Sauerkirschen, roh|Sour cherries, raw|^Cherries, sour, red, raw$|125||raw
Clementine, roh|Clementine, raw|^Clementines, raw$|80||raw
Johannisbeeren, rot und weiß, roh|Red and white currants, raw|^Currants, red and white, raw$|100||raw
Datteln, Medjool|Medjool dates|^Dates, medjool$|30|dates
Feige, roh|Fig, raw|^Figs, raw$|80|figs|raw
Feigen, getrocknet|Figs, dried|^Figs, dried, uncooked$|30|
Weintrauben, roh|Grapes, raw|^Grapes, red or green.*raw$|125|grapes|raw
Grapefruit, rosa, roh|Pink grapefruit, raw|^Grapefruit, raw, pink and red, all areas$|150||raw
Guave, roh|Guava, raw|^Guavas, common, raw$|100|guava|raw
Kiwi, grün, roh|Green kiwi, raw|^Kiwifruit, green, raw$|100|kiwi|raw
Zitrone, ohne Schale, roh|Lemon, peeled, raw|^Lemons, raw, without peel$|30||raw
Limette, roh|Lime, raw|^Limes, raw$|30||raw
Litschi, roh|Lychee, raw|^Litchis, raw$|100||raw
Mango, roh|Mango, raw|^Mangos, raw$|150|mango|raw
Nektarine, roh|Nectarine, raw|^Nectarines, raw$|140|nectarine|raw
Orange, roh|Orange, raw|^Oranges, raw, all commercial varieties$|150|oranges|raw
Pfirsich, roh|Peach, raw|^Peaches, yellow, raw$|150|peaches|raw
Birne, roh|Pear, raw|^Pears, raw$|160|pear|raw
Birne, Konserve in Saft|Pear, canned in juice|^Pears, canned, juice pack, solids and liquids$|125|
Ananas, roh|Pineapple, raw|^Pineapple, raw, all varieties$|150|pineapple|raw
Ananas, Konserve in Saft|Pineapple, canned in juice|^Pineapple, canned, juice pack, drained$|125|
Pflaume, roh|Plum, raw|^Plums, raw$|100|plum|raw
Trockenpflaumen|Prunes, dried|^Plums, dried.*uncooked$|30|prunes
Granatapfel, roh|Pomegranate, raw|^Pomegranates, raw$|100|pomegranate|raw
Himbeeren, roh|Raspberries, raw|^Raspberries, raw$|125||raw
Erdbeeren, roh|Strawberries, raw|^Strawberries, raw$|150|strawberries|raw
Wassermelone, roh|Watermelon, raw|^Watermelon, raw$|200|watermelon|raw
Honigmelone, roh|Honeydew melon, raw|^Melons, honeydew, raw$|150||raw
`);
add('vegetables', `
Brokkoli, roh|Broccoli, raw|^Broccoli, raw$|150||raw
Brokkoli, gekocht|Broccoli, boiled|^Broccoli, cooked, boiled, drained, without salt$|150||prepared
Blumenkohl, roh|Cauliflower, raw|^Cauliflower, raw$|150||raw
Blumenkohl, gekocht|Cauliflower, boiled|^Cauliflower, cooked, boiled, drained, without salt$|150||prepared
Karotte, roh|Carrot, raw|^Carrots, raw$|100||raw
Karotte, gekocht|Carrot, boiled|^Carrots, cooked, boiled, drained, without salt$|150|carrots|prepared
Erbsen, grün, roh|Green peas, raw|^Peas, green, raw$|150||raw
Erbsen, grün, gekocht|Green peas, boiled|^Peas, green, cooked, boiled, drained, without salt$|150|peas|prepared
Spinat, roh|Spinach, raw|^Spinach, raw$|100||raw
Spinat, gekocht|Spinach, boiled|^Spinach, cooked, boiled, drained, without salt$|150||prepared
Spargel, roh|Asparagus, raw|^Asparagus, raw$|200||raw
Spargel, gekocht|Asparagus, boiled|^Asparagus, cooked, boiled, drained$|200||prepared
Grüne Bohnen, roh|Green beans, raw|^Beans, snap, green, raw$|150||raw
Grüne Bohnen, gekocht|Green beans, boiled|^Beans, snap, green, cooked, boiled, drained, without salt$|150||prepared
Rosenkohl, roh|Brussels sprouts, raw|^Brussels sprouts, raw$|150||raw
Rosenkohl, gekocht|Brussels sprouts, boiled|^Brussels sprouts, cooked, boiled, drained, without salt$|150||prepared
Weißkohl, roh|Cabbage, raw|^Cabbage, raw$|150||raw
Weißkohl, gekocht|Cabbage, boiled|^Cabbage, cooked, boiled, drained, without salt$|150||prepared
Rotkohl, roh|Red cabbage, raw|^Cabbage, red, raw$|150||raw
Rotkohl, gekocht|Red cabbage, boiled|^Cabbage, red, cooked, boiled, drained, without salt$|150||prepared
Grünkohl, roh|Kale, raw|^Kale, raw$|100||raw
Grünkohl, gekocht|Kale, boiled|^Kale, cooked, boiled, drained, without salt$|150||prepared
Zucchini, roh|Zucchini, raw|^Squash, summer, zucchini, includes skin, raw$|150||raw
Zucchini, gekocht|Zucchini, boiled|^Squash, summer, zucchini, includes skin, cooked, boiled, drained, without salt$|150||prepared
Aubergine, roh|Eggplant, raw|^Eggplant, raw$|150||raw
Aubergine, gekocht|Eggplant, boiled|^Eggplant, cooked, boiled, drained, without salt$|150||prepared
Paprika, rot, roh|Red pepper, raw|^Peppers, sweet, red, raw$|150||raw
Paprika, grün, roh|Green pepper, raw|^Peppers, sweet, green, raw$|150||raw
Paprika, gelb, roh|Yellow pepper, raw|^Peppers, sweet, yellow, raw$|150||raw
Kürbis, roh|Pumpkin, raw|^Pumpkin, raw$|200||raw
Kürbis, gekocht|Pumpkin, boiled|^Pumpkin, cooked, boiled, drained, without salt$|200|pumpkin|prepared
Champignons, roh|White mushrooms, raw|^Mushrooms, white, raw$|150||raw
Champignons, gekocht|White mushrooms, boiled|^Mushrooms, white, cooked, boiled, drained, without salt$|150||prepared
Zwiebel, roh|Onion, raw|^Onions, raw$|80||raw
Zwiebel, gekocht|Onion, boiled|^Onions, cooked, boiled, drained, without salt$|80||prepared
Knoblauch, roh|Garlic, raw|^Garlic, raw$|5||raw
Rote Bete, roh|Beetroot, raw|^Beets, raw$|150||raw
Rote Bete, gekocht|Beetroot, boiled|^Beets, cooked, boiled, drained$|150|beets|prepared
Stangensellerie, roh|Celery, raw|^Celery, raw$|100||raw
Stangensellerie, gekocht|Celery, boiled|^Celery, cooked, boiled, drained, without salt$|150||prepared
Gurke, mit Schale, roh|Cucumber, skin on, raw|^Cucumber, with peel, raw$|150||raw
Tomate, roh|Tomato, raw|^Tomatoes, red, ripe, raw, year round average$|150||raw
Tomate, Konserve|Tomato, canned|^Tomatoes, red, ripe, canned,.*no salt added$|150|
Kartoffel, roh|Potato, raw|^Potatoes, flesh and skin, raw$|200||raw
Kartoffel, ohne Schale, gekocht|Potato, peeled, boiled|^Potatoes, boiled, cooked without skin, flesh, without salt$|200|potatoes|prepared
Kartoffel, mit Schale, gebacken|Potato, skin on, baked|^Potatoes, baked, flesh and skin, without salt$|200||prepared
Süßkartoffel, roh|Sweet potato, raw|^Sweet potato, raw, unprepared.*$|200||raw
Süßkartoffel, gekocht|Sweet potato, boiled|^Sweet potato, cooked, boiled, without skin$|200|sweet-potato|prepared
Süßkartoffel, gebacken|Sweet potato, baked|^Sweet potato, cooked, baked in skin, flesh, without salt$|200||prepared
Linsen, gekocht|Lentils, boiled|^Lentils, mature seeds, cooked, boiled, without salt$|150|lentils|prepared
Linsen, trocken|Lentils, dried|^Lentils, raw$|60||raw
Kichererbsen, gekocht|Chickpeas, boiled|^Chickpeas.*mature seeds, cooked, boiled, without salt$|150|chickpeas|prepared
Kichererbsen, trocken|Chickpeas, dried|^Chickpeas.*mature seeds, raw$|60||raw
Kidneybohnen, rot, gekocht|Red kidney beans, boiled|^Beans, kidney, red, mature seeds, cooked, boiled, without salt$|150|kidney-beans|prepared
Kidneybohnen, rot, Konserve|Red kidney beans, canned|^Beans, kidney, red, mature seeds, canned, solids and liquids$|150|kidney-beans
Weiße Bohnen, gekocht|White beans, boiled|^Beans, white, mature seeds, cooked, boiled, without salt$|150||prepared
Schwarze Bohnen, gekocht|Black beans, boiled|^Beans, black, mature seeds, cooked, boiled, without salt$|150|black-beans|prepared
Sojabohnen, mit Salz gekocht|Soybeans, boiled with salt|^Soybeans, mature seeds, cooked, boiled, with salt$|150||prepared
Tofu, fest|Firm tofu|^Tofu, raw, firm, prepared with calcium sulfate$|150|
Mais, gekocht|Sweetcorn, boiled|^Corn, sweet, yellow, cooked, boiled, drained, without salt$|150|corn|prepared
`);
add('salad', `
Blattsalat, grün, roh|Green leaf lettuce, raw|^Lettuce, green leaf, raw$|80||raw
Blattsalat, rot, roh|Red leaf lettuce, raw|^Lettuce, red leaf, raw$|80||raw
Römersalat, roh|Romaine lettuce, raw|^Lettuce, cos or romaine, raw$|80||raw
Eisbergsalat, roh|Iceberg lettuce, raw|^Lettuce, iceberg.*raw$|80||raw
Kopfsalat, roh|Butterhead lettuce, raw|^Lettuce, butterhead.*raw$|80||raw
Rucola, roh|Arugula, raw|^Arugula, raw$|50||raw
Endivie, roh|Endive, raw|^Endive, raw$|80||raw
Brunnenkresse, roh|Watercress, raw|^Watercress, raw$|50||raw
Chicoréeblätter, roh|Chicory greens, raw|^Chicory greens, raw$|100||raw
Mangold, roh|Swiss chard, raw|^Chard, swiss, raw$|100||raw
Radieschen, roh|Radishes, raw|^Radishes, raw$|80||raw
Fenchel, roh|Fennel bulb, raw|^Fennel, bulb, raw$|150||raw
`);
add('meat', `
Hähnchenbrust, ohne Haut, roh|Chicken breast, skinless, raw|^Chicken, broiler or fryers, breast, skinless, boneless, meat only, raw$|150||raw
Hähnchenbrust, ohne Haut, gebraten|Chicken breast, skinless, roasted|^Chicken, broilers or fryers, breast, meat only, cooked, roasted$|150||prepared
Hähnchenschenkel, Fleisch, roh|Chicken thigh meat, raw|^Chicken, broilers or fryers, dark meat, thigh, meat only, raw$|150||raw
Hähnchenschenkel, Fleisch, gebraten|Chicken thigh meat, roasted|^Chicken, broilers or fryers, thigh, meat only, cooked, roasted$|150||prepared
Putenbrust, Fleisch, roh|Turkey breast meat, raw|^Turkey, whole, breast, meat only, raw$|150||raw
Putenbrust, Fleisch, gebraten|Turkey breast meat, roasted|^Turkey, whole, breast, meat only, cooked, roasted$|150||prepared
Putenhackfleisch, roh|Ground turkey, raw|^Turkey, ground, raw$|150||raw
Putenhackfleisch, gebraten|Ground turkey, cooked|^Turkey, ground, cooked$|150||prepared
Rinderhackfleisch, 95 % mager, roh|Ground beef, 95% lean, raw|^Beef, ground, 95% lean meat / 5% fat, raw$|150||raw
Rinderhackfleisch, 95 % mager, gebraten|Ground beef, 95% lean, pan-broiled|^Beef, ground, 95% lean meat / 5% fat, patty, cooked, pan-broiled$|150||prepared
Rinderfilet, mager, roh|Beef tenderloin, lean, raw|^Beef, loin, tenderloin steak, boneless, separable lean only, trimmed to 0.*all grades, raw$|150||raw
Rinderfilet, mager, gegrillt|Beef tenderloin, lean, grilled|^Beef, loin, tenderloin steak, boneless, separable lean only, trimmed to 0.*all grades, cooked, grilled$|150||prepared
Schweinefilet, mager, roh|Pork tenderloin, lean, raw|^Pork, fresh, loin, tenderloin, separable lean only, raw$|150||raw
Schweinefilet, mager, gebraten|Pork tenderloin, lean, roasted|^Pork, fresh, loin, tenderloin, separable lean only, cooked, roasted$|150||prepared
Lammkeule, mager, roh|Lamb leg, lean, raw|^Lamb, leg, whole.*separable lean only.*choice, raw$|150||raw
Lammkeule, mager, gebraten|Lamb leg, lean, roasted|^Lamb, leg, whole.*separable lean only.*choice, cooked, roasted$|150||prepared
Entenfleisch, ohne Haut, roh|Duck meat, skinless, raw|^Duck, domesticated, meat only, raw$|150||raw
Entenfleisch, ohne Haut, gebraten|Duck meat, skinless, roasted|^Duck, domesticated, meat only, cooked, roasted$|150||prepared
Kaninchen, roh|Rabbit, raw|^Game meat, rabbit, domesticated, composite of cuts, raw$|150||raw
Kaninchen, gebraten|Rabbit, roasted|^Game meat, rabbit, domesticated, composite of cuts, cooked, roasted$|150||prepared
Rinderleber, roh|Beef liver, raw|^Beef, variety meats and by-products, liver, raw$|100||raw
Rinderleber, gebraten|Beef liver, pan-fried|^Beef, variety meats and by-products, liver, cooked, pan-fried$|100||prepared
Schinken, gegart, ca. 11 % Fett|Ham, roasted, approx. 11% fat|^Pork, cured, ham, boneless, regular.*roasted$|50|
Salami, Rind und Schwein|Salami, beef and pork|^Salami, dry or hard, pork, beef$|30|
`);
add('fish', `
Atlantischer Lachs, Zucht, roh|Atlantic salmon, farmed, raw|^Fish, salmon, Atlantic, farmed, raw$|150||raw
Atlantischer Lachs, Zucht, gegart|Atlantic salmon, farmed, cooked|^Fish, salmon, Atlantic, farmed, cooked, dry heat$|150||prepared
Atlantischer Kabeljau, roh|Atlantic cod, raw|^Fish, cod, Atlantic, raw$|150||raw
Atlantischer Kabeljau, gegart|Atlantic cod, cooked|^Fish, cod, Atlantic, cooked, dry heat$|150||prepared
Regenbogenforelle, Zucht, roh|Rainbow trout, farmed, raw|^Fish, trout, rainbow, farmed, raw$|150||raw
Regenbogenforelle, Zucht, gegart|Rainbow trout, farmed, cooked|^Fish, trout, rainbow, farmed, cooked, dry heat$|150||prepared
Atlantische Makrele, roh|Atlantic mackerel, raw|^Fish, mackerel, Atlantic, raw$|150||raw
Atlantische Makrele, gegart|Atlantic mackerel, cooked|^Fish, mackerel, Atlantic, cooked, dry heat$|150||prepared
Atlantischer Hering, roh|Atlantic herring, raw|^Fish, herring, Atlantic, raw$|150||raw
Atlantischer Hering, gegart|Atlantic herring, cooked|^Fish, herring, Atlantic, cooked, dry heat$|150||prepared
Gelbflossen-Thunfisch, roh|Yellowfin tuna, raw|^Fish, tuna, fresh, yellowfin, raw$|150||raw
Gelbflossen-Thunfisch, gegart|Yellowfin tuna, cooked|^Fish, tuna, yellowfin, fresh, cooked, dry heat$|150||prepared
Thunfisch, hell, in Wasser, abgetropft|Light tuna in water, drained|^Fish, tuna, light, canned in water, drained solids.*$|100|
Sardinen, in Öl, abgetropft|Sardines in oil, drained|^Fish, sardine, Atlantic, canned in oil, drained solids with bone$|100|
Tilapia, roh|Tilapia, raw|^Fish, tilapia, raw$|150||raw
Tilapia, gegart|Tilapia, cooked|^Fish, tilapia, cooked, dry heat$|150||prepared
Garnelen, roh, ggf. mit Feuchthaltemitteln|Shrimp, raw, may contain moisture-retaining additives|^Crustaceans, shrimp, mixed species, raw.*$|125||raw
Garnelen, gegart, ggf. mit Feuchthaltemitteln|Shrimp, cooked, may contain moisture-retaining additives|^Crustaceans, shrimp, mixed species, cooked, moist heat.*$|125||prepared
Miesmuscheln, roh|Blue mussels, raw|^Mollusks, mussel, blue, raw$|125||raw
Miesmuscheln, gegart|Blue mussels, cooked|^Mollusks, mussel, blue, cooked, moist heat$|125||prepared
Tintenfisch, roh|Squid, raw|^Mollusks, squid, mixed species, raw$|125||raw
Räucherlachs|Smoked salmon|^Fish, salmon, chinook, smoked$|75|
`);
add('eggs', `
Hühnerei, ganz, roh|Hen egg, whole, raw|^Egg, whole, raw, fresh$|60||raw
Hühnerei, hart gekocht|Hen egg, hard-boiled|^Egg, whole, cooked, hard-boiled$|60||prepared
Hühnerei, pochiert|Hen egg, poached|^Egg, whole, cooked, poached$|60||prepared
Rührei|Scrambled egg|^Egg, whole, cooked, scrambled$|100||prepared
Eiweiß, roh|Egg white, raw|^Egg, white, raw, fresh$|35||raw
Eigelb, roh|Egg yolk, raw|^Egg, yolk, raw, fresh$|20||raw
`);
add('dairy', `
Vollmilch, 3,25 % Fett|Whole milk, 3.25% fat|^Milk, whole, 3.25% milkfat, with added vitamin D$|200|whole-milk
Milch, 2 % Fett|Milk, 2% fat|^Milk, reduced fat, fluid, 2% milkfat, with added vitamin A and vitamin D$|200|reduced-fat-milk
Milch, 1 % Fett|Milk, 1% fat|^Milk, lowfat, fluid, 1% milkfat, with added vitamin A and vitamin D$|200|
Magermilch|Skimmed milk|^Milk, nonfat, fluid, with added vitamin A and vitamin D.*$|200|skim-milk
Buttermilch, fettarm|Buttermilk, low-fat|^Milk, buttermilk, fluid, cultured, lowfat$|200|buttermilk
Naturjoghurt, Vollmilch|Plain whole-milk yogurt|^Yogurt, plain, whole milk$|150|
Naturjoghurt, fettarm|Plain low-fat yogurt|^Yogurt, plain, low fat$|150|
Naturjoghurt, Magermilch|Plain non-fat yogurt|^Yogurt, plain, skim milk$|150|
Griechischer Joghurt, Vollmilch, natur|Greek whole-milk yogurt, plain|^Yogurt, Greek, plain, whole milk$|150|greek-yogurt
Griechischer Joghurt, fettarm, natur|Greek low-fat yogurt, plain|^Yogurt, Greek, plain, lowfat$|150|
Griechischer Joghurt, fettfrei, natur|Greek non-fat yogurt, plain|^Yogurt, Greek, plain, nonfat.*$|150|
Vanillejoghurt, fettarm|Vanilla yogurt, low-fat|^Yogurt, vanilla, low fat.$|150|regular-yogurt
Hüttenkäse, 4 % Fett|Cottage cheese, 4% fat|^Cheese, cottage, creamed, large or small curd$|100|
Hüttenkäse, 1 % Fett|Cottage cheese, 1% fat|^Cheese, cottage, lowfat, 1% milkfat$|100|
Cheddar|Cheddar cheese|^Cheese, cheddar.*Food Distribution.*$|30|
Gouda|Gouda cheese|^Cheese, gouda$|30|
Emmentaler, Schweizer Art|Swiss cheese|^Cheese, swiss$|30|
Mozzarella, Vollmilch|Mozzarella, whole milk|^Cheese, mozzarella, whole milk$|50|
Feta|Feta cheese|^Cheese, feta$|50|
Parmesan, hart|Parmesan, hard|^Cheese, parmesan, hard$|20|
Brie|Brie cheese|^Cheese, brie$|30|
Camembert|Camembert cheese|^Cheese, camembert$|30|
Ricotta, Vollmilch|Ricotta, whole milk|^Cheese, ricotta, whole milk$|80|
Frischkäse|Cream cheese|^Cheese, cream$|30|
Saure Sahne, kultiviert|Sour cream, cultured|^Cream, sour, cultured$|30|
Schlagsahne, flüssig|Heavy whipping cream, liquid|^Cream, fluid, heavy whipping$|30|
Kondensmilch, gezuckert|Sweetened condensed milk|^Milk, canned, condensed, sweetened$|20|condensed-milk
Vanilleeis|Vanilla ice cream|^Ice creams, vanilla$|75|ice-cream
`);
add('grains', `
Weißreis, Langkorn, trocken|White long-grain rice, dry|^Rice, white, long-grain, regular, raw, unenriched$|60||raw
Weißreis, Langkorn, gekocht|White long-grain rice, cooked|^Rice, white, long-grain, regular, unenriched, cooked without salt$|150|white-rice|prepared
Naturreis, Langkorn, trocken|Brown long-grain rice, dry|^Rice, brown, long-grain, raw.*$|60||raw
Naturreis, Langkorn, gekocht|Brown long-grain rice, cooked|^Rice, brown, long-grain, cooked.*$|150|brown-rice|prepared
Wildreis, trocken|Wild rice, dry|^Wild rice, raw$|60||raw
Wildreis, gekocht|Wild rice, cooked|^Wild rice, cooked$|150|wild-rice|prepared
Quinoa, trocken|Quinoa, dry|^Quinoa, uncooked$|60||raw
Quinoa, gekocht|Quinoa, cooked|^Quinoa, cooked$|150|quinoa|prepared
Bulgur, trocken|Bulgur, dry|^Bulgur, dry$|60||raw
Bulgur, gekocht|Bulgur, cooked|^Bulgur, cooked$|150|bulgur|prepared
Couscous, trocken|Couscous, dry|^Couscous, dry$|60||raw
Couscous, gekocht|Couscous, cooked|^Couscous, cooked$|150|couscous|prepared
Graupen, trocken|Pearled barley, dry|^Barley, pearled, raw$|60||raw
Graupen, gekocht|Pearled barley, cooked|^Barley, pearled, cooked$|150|barley|prepared
Buchweizen, geröstet, trocken|Buckwheat groats, roasted, dry|^Buckwheat groats, roasted, dry$|60||raw
Buchweizen, geröstet, gekocht|Buckwheat groats, roasted, cooked|^Buckwheat groats, roasted, cooked$|150|buckwheat|prepared
Hirse, trocken|Millet, dry|^Millet, raw$|60||raw
Hirse, gekocht|Millet, cooked|^Millet, cooked$|150||prepared
Haferflocken, trocken|Rolled oats, dry|^Cereals, oats, regular and quick, not fortified, dry$|50||raw
Haferbrei, mit Wasser gekocht|Oatmeal, cooked with water|^Cereals, oats, regular and quick, unenriched, cooked with water.*without salt$|200|oats|prepared
Nudeln, trocken|Pasta, dry|^Pasta, dry, unenriched$|75||raw
Nudeln, gekocht|Pasta, cooked|^Pasta, cooked, unenriched, without added salt$|180|pasta|prepared
Vollkornnudeln, trocken|Whole-wheat pasta, dry|^Pasta, whole-wheat, dry.*$|75||raw
Vollkornnudeln, gekocht|Whole-wheat pasta, cooked|^Pasta, whole-wheat, cooked.*$|180||prepared
Reisnudeln, trocken|Rice noodles, dry|^Rice noodles, dry$|75||raw
Reisnudeln, gekocht|Rice noodles, cooked|^Rice noodles, cooked$|180|rice-noodles|prepared
Weizenmehl, weiß|Wheat flour, white|^Wheat flour, white, all-purpose, unenriched$|50||raw
Vollkornweizenmehl|Whole-grain wheat flour|^Wheat flour, whole-grain.*Food Distribution.*$|50||raw
Roggenmehl, dunkel|Dark rye flour|^Rye flour, dark$|50||raw
Maismehl, Vollkorn, gelb|Yellow whole-grain cornmeal|^Cornmeal, whole-grain, yellow$|50||raw
Weißbrot|White bread|^Bread, white, commercially prepared .includes soft bread crumbs.$|50|white-bread
Weizenvollkornbrot|Whole-wheat bread|^Bread, whole-wheat, commercially prepared$|50|whole-wheat-bread
Roggenbrot|Rye bread|^Bread, rye$|50|rye-bread
Pumpernickel, amerikanische Art|Pumpernickel bread, US style|^Bread, pumpernickel$|50|
Mehrkornbrot|Multigrain bread|^Bread, multi-grain.*$|50|
Haferbrot|Oat bread|^Bread, oat bran$|50|
Fladenbrot, Pita, weiß|White pita bread|^Bread, pita, white, unenriched$|60|pita-bread
Bagel, natur|Plain bagel|^Bagels, plain, unenriched.*$|90|bagels
Brötchen, mit Milch zubereitet|Bread roll, made with milk|^Rolls, dinner, plain, prepared from recipe, made with low fat.*milk$|50|
Englischer Muffin, natur|English muffin, plain|^English muffins, plain, unenriched.*$|60|english-muffins
Croissant, mit Butter|Butter croissant|^Croissants, butter$|60|croissant
Pfannkuchen, aus Backmischung, zubereitet|Pancakes, prepared from complete mix|^Pancakes, plain, dry mix, complete, prepared$|100|pancakes|prepared
Waffel, tiefgekühlt, getoastet|Waffle, frozen, toasted|^Waffles, plain, frozen, ready -to-heat, toasted$|80||prepared
Cornflakes, Ralston|Cornflakes, Ralston|^Cereals ready-to-eat, RALSTON Corn Flakes$|40|cornflakes
Granola, selbst zubereitet|Granola, homemade|^Cereals ready-to-eat, granola, homemade$|50|granola
Reiswaffeln, natur, ungesalzen|Plain rice cakes, unsalted|^Snacks, rice cakes, brown rice, plain, unsalted$|20|rice-cakes
Popcorn, ohne Fett gepufft|Popcorn, air-popped|^Snacks, popcorn, air-popped$|25|popcorn
Salzcracker|Saltine crackers|^Crackers, saltines .includes oyster, soda, soup.$|30|crackers
Weizentortilla|Wheat tortilla|^Tortillas, ready-to-bake or -fry, flour.*$|60|
Mais-Tortillachips, natur|Plain corn tortilla chips|^Snacks, tortilla chips, plain, white corn, salted$|30|tortilla-chips
`);
add('nuts', `
Mandeln|Almonds|^Nuts, almonds$|30|
Walnüsse|Walnuts|^Nuts, walnuts, english$|30|
Haselnüsse|Hazelnuts|^Nuts, hazelnuts or filberts$|30|
Cashewkerne, roh|Cashews, raw|^Nuts, cashew nuts, raw$|30|cashews|raw
Pistazien, roh|Pistachios, raw|^Nuts, pistachio nuts, raw$|30|pistachios|raw
Pekannüsse|Pecans|^Nuts, pecans$|30|
Paranüsse, getrocknet|Brazil nuts, dried|^Nuts, brazilnuts, dried, unblanched$|15|
Macadamianüsse, roh|Macadamia nuts, raw|^Nuts, macadamia nuts, raw$|30||raw
Erdnüsse, roh|Peanuts, raw|^Peanuts, all types, raw$|30|peanuts|raw
Erdnüsse, trocken geröstet, ungesalzen|Peanuts, dry-roasted, unsalted|^Peanuts, all types, dry-roasted, without salt$|30|
Pinienkerne, getrocknet|Pine nuts, dried|^Nuts, pine nuts, dried$|20|
Kürbiskerne, getrocknet|Pumpkin seeds, dried|^Seeds, pumpkin and squash seed kernels, dried$|20|
Sonnenblumenkerne, getrocknet|Sunflower seeds, dried|^Seeds, sunflower seed kernels, dried$|20|
Sesam, ganz, getrocknet|Sesame seeds, whole, dried|^Seeds, sesame seeds, whole, dried$|15|
Leinsamen|Flaxseed|^Seeds, flaxseed$|15|
Chiasamen, getrocknet|Chia seeds, dried|^Seeds, chia seeds, dried$|15|
Kokosnussfleisch, roh|Coconut flesh, raw|^Nuts, coconut meat, raw$|30||raw
Erdnussmus, ohne Salz|Peanut butter, unsalted|^Peanut butter, smooth style, without salt$|20|peanut-butter
`);
add('oils', `
Olivenöl|Olive oil|^Oil, olive, salad or cooking$|10|
Rapsöl|Canola oil|^Oil, canola$|10|
Sonnenblumenöl|Sunflower oil|^Oil, sunflower, linoleic.*$|10|
Sojaöl|Soybean oil|^Oil, soybean, salad or cooking.*$|10|
Sesamöl|Sesame oil|^Oil, sesame, salad or cooking$|10|
Kokosöl|Coconut oil|^Oil, coconut$|10|
Walnussöl|Walnut oil|^Oil, walnut$|10|
Butter, gesalzen|Butter, salted|^Butter, salted$|10|
Butter, ungesalzen|Butter, unsalted|^Butter, without salt$|10|
Butterschmalz|Ghee|^Butter oil, anhydrous$|10|
`);
add('sauces', `
Tomatenketchup|Tomato ketchup|^Catsup$|20|
Senf, gelb, zubereitet|Yellow mustard, prepared|^Mustard, prepared, yellow$|15|
Mayonnaise|Mayonnaise|^Salad dressing, mayonnaise, regular$|15|
Hummus, selbst zubereitet|Hummus, homemade|^Hummus, home prepared$|50|hummus
Salsa, verzehrfertig|Salsa, ready to serve|^Sauce, salsa, ready-to-serve$|50|
Sojasauce, Shoyu|Soy sauce, shoyu|^Soy sauce made from soy and wheat.*$|15|
Tahini, aus geröstetem Sesam|Tahini, roasted sesame|^Seeds, sesame butter, tahini, from roasted and toasted kernels.*$|20|
Tomatensauce, Konserve|Tomato sauce, canned|^Tomato products, canned, sauce$|100|
Tomatenmark, ohne Salz|Tomato paste, no added salt|^Tomato products, canned, paste, without salt added.*$|20|
Barbecuesauce|Barbecue sauce|^Sauce, barbecue$|30|
Essig, Apfel|Apple cider vinegar|^Vinegar, cider$|15|
Essig, Rotwein|Red wine vinegar|^Vinegar, red wine$|15|
French-Dressing, regulär|French dressing, regular|^Salad dressing, french dressing, commercial, regular$|30|
Thousand-Island-Dressing, regulär|Thousand Island dressing, regular|^Salad dressing, thousand island, commercial, regular$|30|
`);
add('drinks', `
Trinkwasser|Drinking water|^Beverages, water, tap, drinking$|250|
Wasser, abgefüllt|Bottled water|^Water, bottled, generic$|250|
Kaffee, aufgebrüht, ohne Zucker|Brewed coffee, unsweetened|^Beverages, coffee, brewed, prepared with tap water$|200|
Espresso, ohne Zucker|Espresso, unsweetened|^Beverages, coffee, brewed, espresso, restaurant-prepared$|30|
Schwarzer Tee, ohne Zucker|Black tea, unsweetened|^Beverages, tea, black, brewed, prepared with tap water$|200|
Grüner Tee, ohne Zucker|Green tea, unsweetened|^Beverages, tea, green, brewed, regular$|200|
Kräutertee, ohne Kamille und Zucker|Herbal tea, other than chamomile, unsweetened|^Beverages, tea, herb, other than chamomile, brewed$|200|
Orangensaft, roh|Orange juice, raw|^Orange juice, raw.*$|150|
Apfelsaft, ungesüßt|Apple juice, unsweetened|^Apple juice, canned or bottled, unsweetened, without added ascorbic acid$|150|
Grapefruitsaft, weiß, roh|White grapefruit juice, raw|^Grapefruit juice, white, raw$|150|
Ananassaft, ungesüßt|Pineapple juice, unsweetened|^Pineapple juice, canned or bottled, unsweetened, without added ascorbic acid$|150|
Traubensaft, ungesüßt|Grape juice, unsweetened|^Grape juice, canned or bottled, unsweetened, without added ascorbic acid$|150|
Tomatensaft, ohne Salz|Tomato juice, no added salt|^Tomato juice, canned, without salt added$|200|
Sojadrink, Original, nicht angereichert|Soy drink, original, unfortified|^Soymilk, original and vanilla, unfortified$|200|soy-milk
Mandeldrink, ungesüßt|Almond drink, unsweetened|^Beverages, almond milk, unsweetened, shelf stable$|200|
Kokoswasser|Coconut water|^Nuts, coconut water.*$|200|
Colagetränk|Cola drink|^Beverages, carbonated, cola, regular$|200|
Zitronen-Limetten-Limonade, koffeinfrei|Lemon-lime soda, caffeine-free|^Beverages, carbonated, lemon-lime soda, no caffeine$|200|
`);
