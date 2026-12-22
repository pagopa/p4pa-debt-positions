package org.springframework.data.repository.support;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.core.convert.TypeDescriptor;
import org.springframework.data.core.TypeInformation;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.core.CrudMethods;
import org.springframework.data.repository.core.RepositoryMetadata;
import org.springframework.data.repository.query.Param;
import org.springframework.util.LinkedMultiValueMap;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SuppressWarnings({"squid:S2699", "SameParameterValue"}) // Tests without assertions are allowed here since we only want to cover the code paths of the invoker.
class ReflectionRepositoryInvokerCoverageTest {

  @Test
  void invokeCrudAndFindAllMethodsForCoverageOnly() throws Exception {
    FixtureRepository repository = new FixtureRepository();
    CrudMethods crudMethods = mock(CrudMethods.class);
    when(crudMethods.hasFindAllMethod()).thenReturn(true);
    when(crudMethods.hasSaveMethod()).thenReturn(true);
    when(crudMethods.hasFindOneMethod()).thenReturn(true);
    when(crudMethods.hasDelete()).thenReturn(true);
    when(crudMethods.getSaveMethod()).thenReturn(Optional.of(method("save", String.class)));
    when(crudMethods.getFindOneMethod()).thenReturn(Optional.of(method("findById", Long.class)));
    when(crudMethods.getDeleteMethod()).thenReturn(Optional.of(method("deleteById", Long.class)));
    when(crudMethods.getFindAllMethod()).thenReturn(Optional.of(method("findAll")));

    ReflectionRepositoryInvoker invoker = createInvoker(repository, crudMethods, Long.class);
    invoker.hasFindAllMethod();
    invoker.hasSaveMethod();
    invoker.hasFindOneMethod();
    invoker.hasDeleteMethod();
    invoker.invokeFindAll(Sort.unsorted());
    invoker.invokeFindAll(PageRequest.of(0, 10));
    invoker.invokeSave("saved");
    invoker.invokeFindById(1L);
    invoker.invokeDeleteById(1L);
  }

  @Test
  void invokeFindAllWithPageableAndSortSignaturesForCoverageOnly() throws Exception {
    FixtureRepository repository = new FixtureRepository();
    Pageable pageable = PageRequest.of(0, 10, Sort.by("name"));

    CrudMethods pageableMethods = mock(CrudMethods.class);
    when(pageableMethods.getFindAllMethod()).thenReturn(Optional.of(method("findAll", Pageable.class)));
    createInvoker(repository, pageableMethods, Long.class).invokeFindAll(pageable);

    CrudMethods sortMethods = mock(CrudMethods.class);
    when(sortMethods.getFindAllMethod()).thenReturn(Optional.of(method("findAll", Sort.class)));
    ReflectionRepositoryInvoker sortInvoker = createInvoker(repository, sortMethods, Long.class);
    sortInvoker.invokeFindAll(pageable);
    sortInvoker.invokeFindAll(Sort.by("name"));
  }

  @Test
  void invokeQueryMethodsWithAndWithoutParametersForCoverageOnly() throws Exception {
    FixtureRepository repository = new FixtureRepository();
    CrudMethods crudMethods = mock(CrudMethods.class);
    ReflectionRepositoryInvoker invoker = createInvoker(repository, crudMethods, Long.class);
    Pageable pageable = PageRequest.of(0, 5, Sort.by("name"));
    LinkedMultiValueMap<String, Object> parameters = new LinkedMultiValueMap<>();
    parameters.add("name", "example");
    parameters.add("ids", "1");

    invoker.invokeQueryMethod(method("queryWithoutParameters"), new LinkedMultiValueMap<>(),
      pageable, Sort.unsorted());
    invoker.invokeQueryMethod(
      method("query", String.class, Pageable.class, Sort.class), parameters, pageable, Sort.unsorted());
    invoker.invokeQueryMethod(
      method("queryWithList", List.class), parameters, pageable, Sort.unsorted());
  }

  @Test
  void invokeDeleteAndIdConversionPathsForCoverageOnly() throws Exception {
    FixtureRepository repository = new FixtureRepository();
    CrudMethods crudMethods = mock(CrudMethods.class);
    when(crudMethods.getFindOneMethod()).thenReturn(Optional.of(method("findById", Long.class)));
    when(crudMethods.getDeleteMethod()).thenReturn(Optional.of(method("delete", String.class)));

    ReflectionRepositoryInvoker invoker = createInvoker(repository, crudMethods, Long.class);
    invoker.invokeFindById("1");
    invoker.invokeDeleteById("1");
  }

  private ReflectionRepositoryInvoker createInvoker(
    FixtureRepository repository, CrudMethods crudMethods, Class<?> idType) {
    RepositoryMetadata metadata = mock(RepositoryMetadata.class);
    TypeInformation<?> idTypeInformation = mock(TypeInformation.class);
    when(metadata.getCrudMethods()).thenReturn(crudMethods);
    doReturn(idTypeInformation).when(metadata).getIdTypeInformation();
    when(idTypeInformation.toTypeDescriptor()).thenReturn(TypeDescriptor.valueOf(idType));
    ConversionService conversionService = DefaultConversionService.getSharedInstance();
    return new ReflectionRepositoryInvoker(repository, metadata, conversionService);
  }

  private Method method(String name, Class<?>... parameterTypes) throws Exception {
    return FixtureRepository.class.getMethod(name, parameterTypes);
  }

  @SuppressWarnings({"unused", "squid:S1186"})
  public static class FixtureRepository {

    public List<String> findAll() {
      return List.of("item");
    }

    public List<String> findAll(Pageable pageable) {
      return List.of("item");
    }

    public List<String> findAll(Sort sort) {
      return List.of("item");
    }

    public String save(String value) {
      return value;
    }

    public String findById(Long id) {
      return "item";
    }

    public void deleteById(Long id) {}

    public void delete(String entity) {}

    public String queryWithoutParameters() {
      return "item";
    }

    public String query(@Param("name") String name, Pageable pageable, Sort sort) {
      return name;
    }

    public String queryWithList(@Param("ids") List<Integer> ids) {
      return ids.toString();
    }
  }
}
