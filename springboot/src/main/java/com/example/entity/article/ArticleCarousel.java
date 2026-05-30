package com.example.entity.article;

public class ArticleCarousel {

    /**主键ID */
    private Integer id;
    /**文章ID */
    private Integer articleId;
    private String articleTitle;
    /**封面 */
    private String cover;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getArticleId() {
        return articleId;
    }

    public void setArticleId(Integer articleId) {
        this.articleId = articleId;
    }

    public String getArticleTitle() {
        return articleTitle;
    }

    public void setArticleTitle(String articleName) {
        this.articleTitle = articleName;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }
}
