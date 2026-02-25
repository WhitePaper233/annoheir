package top.whitepaper233;

import com.google.auto.service.AutoService;
import com.squareup.javapoet.*;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.TypeParameterElement;
import javax.lang.model.util.Elements;
import javax.tools.Diagnostic;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

@SupportedAnnotationTypes({
        "top.whitepaper233.ListClass"
})
@SupportedSourceVersion(SourceVersion.RELEASE_21)
@AutoService(Processor.class)
public class ListClassProcessor extends AbstractProcessor {
    private Filer filer;
    private Elements elementsUtils;
    private Messager messager;

    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        filer = processingEnv.getFiler();
        elementsUtils = processingEnv.getElementUtils();
        messager = processingEnv.getMessager();
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment env) {
        for (var element : env.getElementsAnnotatedWith(ListClass.class)) {
            if (element.getKind() != ElementKind.CLASS) {
                messager.printMessage(Diagnostic.Kind.ERROR, "@ListClass can only be applied to classes", element);
                continue;
            }
            try {
                generateListClass((TypeElement) element);
            } catch (IOException e) {
                messager.printMessage(Diagnostic.Kind.ERROR, "Failed to generate list class: " + e.getMessage(),
                        element);
            }
        }
        return true;
    }

    private void generateListClass(TypeElement element) throws IOException {
        var rawClassName = element.getSimpleName().toString();
        var packageName = elementsUtils.getPackageOf(element).getQualifiedName().toString();
        var generatedClassName = rawClassName + "List";

        var typeVariables = new ArrayList<TypeVariableName>();
        for (TypeParameterElement param : element.getTypeParameters()) {
            typeVariables.add(TypeVariableName.get(param));
        }

        TypeName originalTypeName;
        if (typeVariables.isEmpty()) {
            originalTypeName = ClassName.get(packageName, rawClassName);
        } else {
            originalTypeName = ParameterizedTypeName.get(
                    ClassName.get(packageName, rawClassName),
                    typeVariables.toArray(new TypeName[]{})
            );
        }

        var classBuilder = TypeSpec.classBuilder(generatedClassName)
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(AnnotationSpec.builder(Generated.class)
                        .addMember("value", "$S", "top.whitepaper233.processor.ListClassProcessor")
                        .addMember("date", "$S", java.time.LocalDate.now().toString())
                        .build()
                );
        if (!typeVariables.isEmpty()) {
            classBuilder.addTypeVariables(typeVariables);
        }
        var arrayListSuperClass = ParameterizedTypeName.get(
                ClassName.get(ArrayList.class),
                originalTypeName
        );
        classBuilder.superclass(arrayListSuperClass);

        ParameterizedTypeName listInterface = ParameterizedTypeName.get(
                ClassName.get(List.class),
                originalTypeName
        );
        classBuilder.addSuperinterface(listInterface);

        var noArgsConstructor = MethodSpec.constructorBuilder()
                .addModifiers(Modifier.PUBLIC)
                .addStatement("super()")
                .build();
        classBuilder.addMethod(noArgsConstructor);

        var wildCardTypeName = WildcardTypeName.subtypeOf(originalTypeName);
        var collectionParameterizedType = ParameterizedTypeName.get(
                ClassName.get(Collection.class),
                wildCardTypeName
        );
        var collectionConstructor = MethodSpec.constructorBuilder()
                .addModifiers(Modifier.PUBLIC)
                .addParameter(collectionParameterizedType, "c")
                .addStatement("super(c)")
                .build();
        classBuilder.addMethod(collectionConstructor);

        JavaFile.builder(packageName, classBuilder.build())
                .build()
                .writeTo(filer);
    }
}
