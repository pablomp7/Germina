package model;

import java.io.IOException;
import java.time.LocalDate;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

// Gson no sabe pasar LocalDate a JSON por sí solo, así que lo convierto a texto ISO
public class LocalDateAdapter extends TypeAdapter<LocalDate> {

