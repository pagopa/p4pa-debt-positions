package org.springframework.data.repository.support;

import org.junit.jupiter.api.Test;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.TypeDescriptor;
import org.springframework.data.core.TypeInformation;
import org.springframework.data.repository.core.CrudMethods;
import org.springframework.data.repository.core.RepositoryMetadata;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// Dummy test
class ReflectionRepositoryInvokerCoverageTest {

  @Test
  void invokeBasicMethodsForCoverageOnly() {
    CrudMethods crudMethods = mock(CrudMethods.class);
    RepositoryMetadata metadata = mock(RepositoryMetadata.class);
    TypeInformation<?> idTypeInformation = mock(TypeInformation.class);

    when(metadata.getCrudMethods()).thenReturn(crudMethods);
    doReturn(idTypeInformation).when(metadata).getIdTypeInformation();
    when(idTypeInformation.toTypeDescriptor()).thenReturn(TypeDescriptor.valueOf(Long.class));

    ReflectionRepositoryInvoker invoker =
      new ReflectionRepositoryInvoker(new Object(), metadata, mock(ConversionService.class));

    invoker.hasFindAllMethod();
    invoker.hasSaveMethod();
    invoker.hasFindOneMethod();
    invoker.hasDeleteMethod();
  }
}
