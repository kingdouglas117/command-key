advancement revoke @s only sharedkeys:use
execute unless score @s ck_held matches 1.. if items entity @s weapon.mainhand minecraft:stick[minecraft:custom_data~{shared_key:1b}] run function sharedkeys:read
scoreboard players set @s ck_held 2
