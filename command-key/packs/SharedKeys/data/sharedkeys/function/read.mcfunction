# Only numeric IDs can reach the lookup macro. Never execute command text from an item.
execute store result storage sharedkeys:temp lookup.a int 1 run data get entity @s SelectedItem.components."minecraft:custom_data".ck_a
execute store result storage sharedkeys:temp lookup.b int 1 run data get entity @s SelectedItem.components."minecraft:custom_data".ck_b
function sharedkeys:lookup with storage sharedkeys:temp lookup
