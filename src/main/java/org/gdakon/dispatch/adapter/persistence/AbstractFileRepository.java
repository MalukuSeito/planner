package org.gdakon.dispatch.adapter.persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.stream.Collectors;

public abstract class AbstractFileRepository<T, I> {
  private final String file;
  protected List<T> cache = null;

  public AbstractFileRepository(final String file) {
    this.file = file;
  }

  protected abstract T map(String s);
  protected abstract String map(T t);
  protected abstract I id(T t);

  protected void load() {
    if (cache != null) {
      return;
    }
    File f = new File(file);
    if (!f.exists()) {
      try {
        if (!f.createNewFile()) {
          throw new IllegalStateException("Cannot create file " + f.getAbsolutePath());
        }
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
    try(BufferedReader br = new BufferedReader(new FileReader(f))) {
      cache = br.lines().map(this::map).collect(Collectors.toCollection(ArrayList::new));
    }
    catch(Exception e) {
      throw new RuntimeException(e);
    }
  }

  protected void save() {
    if (cache == null) {
      return;
    }
    try(BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
      for (T t : cache) {
        bw.write(map(t));
        bw.newLine();
      }
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public List<T> view() {
    load();
    return Collections.unmodifiableList(cache);
  }

  public Optional<T> find(final I id) {
    load();
    return cache.stream().filter(l->id(l).equals(id)).findFirst();
  }

  private void replaceOrAdd(T t) {
    for (ListIterator<T> iterator = cache.listIterator(); iterator.hasNext(); ) {
      final T tt = iterator.next();
      if (id(t).equals(id(tt))) {
        iterator.set(t);
        return;
      }
    }
    cache.add(t);
  }

  public void save(final T t) {
    load();
    replaceOrAdd(t);
    save();
  }

  public void delete(final I id) {
    load();
    cache.removeIf(l->id(l).equals(id));
    save();
  }
}
