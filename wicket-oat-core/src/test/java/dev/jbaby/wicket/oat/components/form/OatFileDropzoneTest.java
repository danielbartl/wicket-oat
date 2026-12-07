package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.markup.html.form.upload.FileUpload;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatFileDropzone: an area files can be dropped on, or clicked to choose them, for several files at once. */
class OatFileDropzoneTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenADropzone_whenRendered_thenItIsOatsUploadAroundAFileInputForSeveralFiles() {
        // given
        OatFileDropzone dropzone = new OatFileDropzone("dropzone", "Attachments", Model.ofList(List.<FileUpload>of()));

        // when
        tester.startComponentInPage(dropzone);

        // then
        TagTester input = tester.getTagByWicketId("input");
        assertThat(input.getAttribute("type")).isEqualTo("file");
        assertThat(input.getAttribute("multiple")).isEqualTo("multiple");
        assertThat(tester.getLastResponseAsString()).contains("<ot-upload>");
    }

    @Test
    void givenADropzone_whenRendered_thenItsTextsComeFromTheResources() {
        // given
        OatFileDropzone dropzone = new OatFileDropzone("dropzone", "Files", Model.ofList(List.<FileUpload>of()));

        // when
        tester.startComponentInPage(dropzone);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("aria-label=\"Choose files\"")
                .contains("Drop files here or click to choose");
    }
}
