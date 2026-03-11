# SymptomSpreadType
SymptomSpreadType in an interface which is used to express certain spread behaviour it has methods to spread, get if a entity is targetable and all targets in a Entity's area, ofcourse all abstract.

## Version

-  [0.5.0](#050)
-  [below 0.5.0](#below-050)

## 0.5.0
### spread

```java
public void spread(Level level, Symptom symptom, int severity, int randomNum, DiseaseContext ctx, Disease disease)
```
arguments:

- level : this is the world/level of the infected entity
- symptom : this is the symptom attempting to spread
- severity : this is the severity of the given symptom
- randomNum : this is a random integer whose range is defined by the symptom
- ctx : this is some more context of the operation
- disease : this is the disease who the symptom belongs to

also see: 

- [DiseaseContext](DiseaseContext.md)

<b>Note: it is notable that when programing this you should use some randomness (this is why random num is provided) to make it look more natural and not Computer simulated</b>

### canApply

```java
public boolean canApply(Level level, Symptom symptom, int severity, int randomNum, DiseaseContext ctx)
```
arguments:

- level : this is the world/level of the infected entity
- symoptom : this is a symptom (can be used to fetch values or do behaviour symptom specific)
- severity : this is the severity ofd the given symptom
- randomNum this is a randomNumber whose range may or may not be influenced by the symptom (this depends on the developer calling this method (it is advised to always use the symptoms defined range as this can evade errors))
- ctx : this is the context in the use case

returns:

true if the SymptomSpreadType can apply the symptom with the given context

also see:

- [DiseaseContext](DiseaseContext.md)

### getPossibleTargets

```java
public List<LivingEntity> getPossibleTargets(Level level, Symptom symptom, int severity, DiseaseContext ctx)
```
arguments:

- level : this is the world/level that the checking entity is on
- symptom : this is the symptom that can bve used for the targeting behaviour
- severity : this is the severity of the given symptom
- ctx : this is the context of the situation in which the check happens

returns:

a list of possible targets for the given context

also see:

- [DiseaseContext](DiseaseContext.md)

## below 0.5.0

this was an Enum with set behaviours

- WATER_BORNE -> no behaviour implemented
- TOUCH_BORNE -> will put it self in tag form on an item with a expiry date too
- AIR_BORNE -> attempts to spread to all entities in a certain radius with a setg chance of succeding
