package edu.uncc.assessment05;

import com.google.firebase.firestore.PropertyName;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Podcast {
    String artworkUrl100, collectionName, artistName, releaseDate, podcastId;
    List<String> genres;

    public Podcast() {
    }

    public Podcast(JSONObject jsonObject) throws JSONException {
        this.artworkUrl100 = jsonObject.getString("artworkUrl100");
        this.collectionName = jsonObject.getString("collectionName");
        this.artistName = jsonObject.getString("artistName");
        JSONArray genresArray = jsonObject.getJSONArray("genres");
        List<String> genresList = new ArrayList<>();
        for (int i = 0; i < genresArray.length(); i++) {
            genresList.add(genresArray.getString(i));
        }
        this.genres = genresList;
        this.releaseDate = jsonObject.getString("releaseDate");
    }

    public Podcast(String artworkUrl100, String collectionName, String artistName, List<String> genres, String releaseDate, String podcastId) {
        this.artworkUrl100 = artworkUrl100;
        this.collectionName = collectionName;
        this.artistName = artistName;
        this.genres = Arrays.asList(String.valueOf(genres));
        this.releaseDate = releaseDate;
    }

    public String getArtworkUrl100() {
        return artworkUrl100;
    }

    public void setArtworkUrl100(String artworkUrl100) {
        this.artworkUrl100 = artworkUrl100;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(String collectionName) {
        this.collectionName = collectionName;
    }

    public String getArtistName() {
        return artistName;
    }

    public void setArtistName(String artistName) {
        this.artistName = artistName;
    }

    public List<String> getGenres() {
        return genres;
    }

    public void setGenres(List<String> genres) {
        this.genres = genres;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getPodcastId() {
        return podcastId;
    }

    public void setPodcastId(String podcastId) {
        this.podcastId = podcastId;
    }

    @Override
    public String toString() {
        return "Podcast{" +
                "artworkUrl100='" + artworkUrl100 + '\'' +
                ", collectionName='" + collectionName + '\'' +
                ", artistName='" + artistName + '\'' +
                ", releaseDate='" + releaseDate + '\'' +
                ", genres=" + genres +
                '}';
    }
}
