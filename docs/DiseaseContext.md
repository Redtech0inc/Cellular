# DiseaseContext

this is a record containing importaint info about the targeted entity, Disease and Diseasebehaviour values

## Versions

- [0.5.0](#050)
- [below 0.5.0](#below-050)

## 0.5.0
added:
### parse

```java
public DiseaseContext parse()
```

returns:

- this is a exact copy of this DiseaseContext which can be parsed into a method ensureing that no changes in original values can be made

I know this might be redundant but with future updates some things parsed in may have to be copied to make sure that objects stay immutable from inside of methods 

## below 0.5.0

### Constructor

```java
public DiseaseContext(DiseaseType type, long age, long specialTicksPassed, LivingEntity entity)
```

arguments:

- type : this is the type of the desired disease
- age : this is how old the desired behaviour component is in ticks
- specialTicksPassed : this is how many ticks where thge disease tried to spread and or mutate
- entity : this is the target of the desired use case

below are methods that are added on top of the natural record methods

### entityType

```java
public EntityType<?> entityType()
```
returns:

- a generic entity type of the given entity or null if not provided
