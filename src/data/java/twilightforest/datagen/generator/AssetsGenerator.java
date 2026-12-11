package twilightforest.datagen.generator;

import net.neoforged.neoforge.data.event.GatherDataEvent;
import tamaized.beanification.Component;
import twilightforest.datagen.assets.*;
import twilightforest.datagen.assets.models.ModelGenerator;

@Component
public class AssetsGenerator {

	public void generate(GatherDataEvent.Client event) {
		event.addProvider(AtlasGenerator::new);
		event.addProvider(EquipmentAssetsGenerator::new);
		event.addProvider(ModelGenerator::new);
		event.addProvider(ParticleGenerator::new);
		event.addProvider(SoundGenerator::new);
		//run last because of subtitles
		event.addProvider(LangGenerator::new);
	}
}
