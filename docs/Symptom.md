# Symptom
Symptoms are the way that disease may spread, to do so there is an abstract class under
`com.cellular.cellular.disease.Symptom`. this is the basis which all symptoms E.g:`cellular:Coughing` extend upon. Symptoms are also implement the DiseaseBehaviourComponent interface

## Versions

- [0.5.0](#050)
- [below 0.5.0](#below-050)

## 0.5.0
### Constructor
```java
public Symptom(RegistryObject<SpreadType> spreadType);
```
arguments:

- spreadType : this is the registryobject of a spread type which dictates how a symptom may spread in its souroundings. the reason this is a registryObject and not just a SpreadType is because when a symptom gets instanced it is to sson in the registries lifecycle so the class fetches the value later upon request

## below 0.5.0
### Constructor
```java
public Symptom(SpreadType spreadType);
```
arguemtns:

-spreadType : this a Enum value from SymptomSpreadTypes.java which can give it 1 of 2 implemented behaviours

## also see

- [SymptomSpreadType](SymptomSpreadType.md)
