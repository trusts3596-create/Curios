/*
 * Copyright (c) 2018-2024 C4
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Curios is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package top.theillusivec4.curios.api.event;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import org.jetbrains.annotations.NotNull;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.common.slot.SlotTypePredicate;
import top.theillusivec4.curios.api.type.ISlotType;

/**
 * Fired when the curio attribute modifiers of an ItemStack are computed.
 */
public class CurioAttributeModifierEvent {

  public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
      listeners -> event -> {
        for (Listener listener : listeners) {
          listener.onAttributeModifier(event);
        }
      });

  public interface Listener {
    void onAttributeModifier(CurioAttributeModifierEvent event);
  }

  private final ItemStack stack;
  private final CurioAttributeModifiers defaultModifiers;
  private CurioAttributeModifiersBuilder builder;

  @ApiStatus.Internal
  public CurioAttributeModifierEvent(ItemStack stack, CurioAttributeModifiers defaultModifiers) {
    this.stack = stack;
    this.defaultModifiers = defaultModifiers;
  }

  public ItemStack getItemStack() {
    return this.stack;
  }

  public CurioAttributeModifiers getDefaultModifiers() {
    return this.defaultModifiers;
  }

  public List<CurioAttributeModifiers.Entry> getImmutableModifiers() {
    return this.builder == null ? this.defaultModifiers.modifiers() : this.builder.getEntryView();
  }

  public boolean addModifier(Holder<Attribute> attribute, AttributeModifier modifier,
                             SlotTypePredicate slotTypePredicate) {
    return this.getBuilder().addModifier(attribute, modifier, slotTypePredicate);
  }

  public boolean addModifier(Holder<Attribute> attribute, AttributeModifier modifier,
                             String... slot) {
    return this.addModifier(attribute, modifier, SlotTypePredicate.builder().withId(slot).build());
  }

  public boolean addModifier(Holder<Attribute> attribute, AttributeModifier modifier,
                             ISlotType... slotType) {
    return this.addModifier(attribute, modifier,
                            Arrays.stream(slotType).map(ISlotType::getId).toArray(String[]::new));
  }

  public boolean addModifier(Holder<Attribute> attribute, AttributeModifier modifier) {
    return this.addModifier(attribute, modifier, SlotTypePredicate.ANY);
  }

  public boolean removeModifier(Holder<Attribute> attribute, Identifier modifierId) {
    return this.getBuilder().removeModifier(attribute, modifierId);
  }

  public void replaceModifier(Holder<Attribute> attribute, AttributeModifier modifier,
                              String... slot) {
    this.replaceModifier(attribute, modifier, SlotTypePredicate.builder().withId(slot).build());
  }

  public void replaceModifier(Holder<Attribute> attribute, AttributeModifier modifier,
                              ISlotType... slotType) {
    this.replaceModifier(attribute, modifier,
                         Arrays.stream(slotType).map(ISlotType::getId).toArray(String[]::new));
  }

  public void replaceModifier(Holder<Attribute> attribute, AttributeModifier modifier,
                              SlotTypePredicate slotTypePredicate) {
    this.getBuilder().replaceModifier(attribute, modifier, slotTypePredicate);
  }

  public boolean removeIf(Predicate<CurioAttributeModifiers.Entry> condition) {
    return this.getBuilder().removeIf(condition);
  }

  public boolean removeAllModifiersFor(Holder<Attribute> attribute) {
    return this.getBuilder().removeIf(entry -> entry.attributeHolder().equals(attribute));
  }

  public void clearModifiers() {
    this.getBuilder().clear();
  }

  public CurioAttributeModifiers build() {
    return this.builder == null ? this.defaultModifiers :
           this.builder.build(this.defaultModifiers.showInTooltip());
  }

  private CurioAttributeModifiersBuilder getBuilder() {

    if (this.builder == null) {
      this.builder = new CurioAttributeModifiersBuilder(this.defaultModifiers);
    }
    return this.builder;
  }

  private static class CurioAttributeModifiersBuilder {

    private final List<CurioAttributeModifiers.Entry> entries;
    private final Map<Key, CurioAttributeModifiers.Entry> entriesByKey;

    CurioAttributeModifiersBuilder(CurioAttributeModifiers defaultModifiers) {
      this.entries = new LinkedList<>();
      this.entriesByKey = new HashMap<>(defaultModifiers.modifiers().size());

      for (CurioAttributeModifiers.Entry entry : defaultModifiers.modifiers()) {
        this.entries.add(entry);
        this.entriesByKey.put(new Key(entry.attributeHolder(), entry.modifier().id()), entry);
      }
    }

    List<CurioAttributeModifiers.Entry> getEntryView() {
      return Collections.unmodifiableList(this.entries);
    }

    boolean addModifier(Holder<Attribute> attribute, AttributeModifier modifier,
                        SlotTypePredicate slotTypePredicate) {
      Key key = new Key(attribute, modifier.id());

      if (this.entriesByKey.containsKey(key)) {
        return false;
      }
      CurioAttributeModifiers.Entry entry =
          new CurioAttributeModifiers.Entry(attribute, modifier, slotTypePredicate);
      this.entries.add(entry);
      this.entriesByKey.put(key, entry);
      return true;
    }

    boolean removeModifier(Holder<Attribute> attribute, Identifier id) {
      CurioAttributeModifiers.Entry entry =
          this.entriesByKey.remove(new Key(attribute, id));

      if (entry != null) {
        this.entries.remove(entry);
        return true;
      }
      return false;
    }

    @SuppressWarnings("UnusedReturnValue")
    @Nullable
    CurioAttributeModifiers.Entry replaceModifier(Holder<Attribute> attribute,
                                                  AttributeModifier modifier,
                                                  SlotTypePredicate slotTypePredicate) {
      Key key = new Key(attribute, modifier.id());
      CurioAttributeModifiers.Entry entry =
          new CurioAttributeModifiers.Entry(attribute, modifier, slotTypePredicate);

      if (this.entriesByKey.containsKey(key)) {
        CurioAttributeModifiers.Entry previousEntry = this.entriesByKey.get(key);
        int index = this.entries.indexOf(previousEntry);

        if (index != -1) {
          this.entries.set(index, entry);
        } else {
          this.entries.add(entry);
        }
        this.entriesByKey.put(key, entry);
        return previousEntry;
      } else {
        this.entries.add(entry);
        this.entriesByKey.put(key, entry);
        return null;
      }
    }

    boolean removeIf(Predicate<CurioAttributeModifiers.Entry> condition) {
      this.entries.removeIf(condition);
      return this.entriesByKey.values().removeIf(condition);
    }

    void clear() {
      this.entries.clear();
      this.entriesByKey.clear();
    }

    public CurioAttributeModifiers build(boolean showInTooltip) {
      return new CurioAttributeModifiers(ImmutableList.copyOf(this.entries), showInTooltip);
    }

    private record Key(Holder<? extends Attribute> attribute, Identifier id) {
    }
  }
}
