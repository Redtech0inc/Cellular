# SymptomSpreadType
SymptomSpreadType in an interface which is used to express certain spread behaviour it has methods to spread, get if a entity is targetable and all targets in a Entity's area, ofcourse all abstract.

## Constructor:

```java
public void spread(Level level, Symptom symptom, int severity, int randomNum, DiseaseContext ctx, Disease disease)
```
given arguments:

- level : this is the level of the infected Entity
- symptom : this is the symptom attempting to spread
- severity : this is the severity of the given symptom
- randomNum : this is a random integer whose range is defined by the symptom
- ctx : this is some more context of the operation for more info click the link under `see also`
- disease : this is the disease who the symptom belongs to

also see: 

- [DiseaseContext](DiseaseContext.md)

<b>Note: it is notable that when programing this you should use some randomness (this is why random num is provided) to make it look more natural and not Computer simulated</b>
