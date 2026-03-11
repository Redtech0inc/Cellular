# Symptom
Symptoms are the way that disease may spread, to do so there is an abstract class under
`com.cellular.cellular.disease.Symptom`. this is the basis which all symptoms E.g:`cellular:Coughing` extend upon. Symptoms are also implement the DiseaseBehaviourComponent interface

## Versions

- [0.5.0](#050)
- [below 0.5.0](#below-050)

## 0.5.0
changed:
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
arguments:

- spreadType : this a Enum value from SymptomSpreadTypes.java which can give it 1 of 2 implemented behaviours

### onUpdate
this method gets called when the DiseaseBehaviour holding this disease chnages it's severity value in the map.
it is also Inherited from DiseaseBehaviourComponent

```java
public void onUpdate(DiseaseBehaviour behaviour, int severity, BehaviourUpdateReason reason)
```
arguments:

- behaviour : this is the behaviour of the disease that the symptom is part of
- severity : this is the new severity of symptom in the DiseaseBehaviour symptoms map
- reason : this is a enum value which tells the method why it got updated

## also see

- [SymptomSpreadType](SymptomSpreadType.md)
- [DiseaseBehaviour](DiseaseBehaviour.md)
- [DiseaseBehaviourComponent](DiseaseBehaviourComponent.md)
- [BehaviourUpdateReason](BehaviourUpdateReason.md)
