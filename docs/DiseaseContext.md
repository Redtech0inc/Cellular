# DiseaseContext

this is a record containing importaint info about targeted entities and Diseasebehaviour values

## Constructor

```java
public DiseaseContext(DiseaseType type, long age, long specialTicksPassed, LivingEntity entity)
```

arguments:

- type : this is the type of the desired disease
- age : this is how old the desired behaviour component is in ticks
- specialTicksPassed : this is how many ticks where thge disease tried to spread and or mutate
- entity : this is the target of the desired use case

## Custom added methods
these are methods that are added on top of the natural record methods

### entityType

```java
public EntityType<?> entityType()
```
returns:

- a generic entity type of the given entity

### parse

```java
public DiseaseContext parse()
```

returns:

- this is a exact copy of this DiseaseContext which can be parsed into a method ensureing that no changes in original values can be made

I know this might be redundant but with future updates some things parsed in may have to be copied to make sure that objects stay immutable from inside of methods 
