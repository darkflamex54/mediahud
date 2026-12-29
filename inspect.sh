set -e
CP=$(gradle -q -I inspect.gradle printClasspath | sed -n 's/^CP://p' | paste -sd:)
JAR=$(echo "$CP" | tr : '\n' | grep -i minecraft | grep -E '\.jar$' | while read j; do unzip -l "$j" | grep -q 'net/minecraft/client/multiplayer/ClientLevel.class' && echo "$j" && break; done)
echo "JAR=$JAR"
for c in net.minecraft.client.renderer.entity.player.AvatarRenderer net.minecraft.client.renderer.entity.LivingEntityRenderer; do
  echo "=== $c"; javap -p -cp "$CP" $c | grep -E 'class |extractRenderState|scale|submit|NameTag|Name'
done
for c in net.minecraft.client.renderer.entity.state.EntityRenderState net.minecraft.client.renderer.entity.state.LivingEntityRenderState net.minecraft.client.renderer.entity.state.AvatarRenderState; do
  echo "=== $c"; javap -p -cp "$CP" $c | grep -E 'class |scale|Scale|nameTag|boundingBox|shadow'
done
echo "=== extract"
javap -c -p -cp "$CP" net.minecraft.client.renderer.entity.LivingEntityRenderer | grep -A140 'public void extractRenderState(T, S, float)' | grep -E 'scale|Scale'
echo "=== inventory preview"
javap -c -p -cp "$CP" net.minecraft.client.gui.screens.inventory.InventoryScreen | grep -E 'static|extractEntityInInventory|scale|boundingBox' | head -30
echo "=== slider"
javap -p -cp "$CP" net.minecraft.client.gui.components.AbstractSliderButton net.minecraft.client.gui.components.AbstractWidget
