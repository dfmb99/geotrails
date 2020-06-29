import React, {CSSProperties, FC, useEffect, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {feedbackToProps, StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {Form} from 'react-bootstrap';
import './CreateReport.css'
import {Button, Chip, Switch} from "@material-ui/core";
import {sendReport, sendReportPics} from "../../../http/http";
import {Report} from "../../../http/httpTypes";

interface IProps extends RouteComponentProps<any>, StateProps {
}

const ChipStyle: CSSProperties = {
    margin: '1.2vh 0.5vh',
    backgroundColor: 'white',
    border: 'solid',
    borderWidth: '1px',
    color: '#3e8e41'
}

const CreateReport: FC<IProps> = (props) => {

    const [pics, setPics] = useState<FileList | null>(null);
    const [report, setReport] = useState<Report>({
        description: '',
        feedback: false,
        owner: '',
        screenshots: [],
        status: 3,
        type: '',
        related: []
    })

    useEffect(() => {
        setReport({...report, owner: props.user})
    }, [props.token])

    const changeReport = (event: any) => {
        const value = event.currentTarget.value
        const id = event.currentTarget.id
        switch (id) {
            case "typeId":
                setReport({...report, type: value})
                break;
            case "descriptionId":
                setReport({...report, description: value})
                break;
        }
    }

    const submit = () => {
        console.log(report)
        if (report.type !== '' && report.description !== '') {
            sendReport(props.token, report).then(
                response => {
                    if (pics !== null) {
                        let photos = new FormData()
                        for (let i = 0; i < pics.length; i++) {
                            photos.append(`files`, pics[i]);
                        }
                        sendReportPics(props.token, response.data, photos).then(
                            response => {
                                props.setFeedback({message: props.idiom.report.success, type: "success", isOpen: true})
                                props.history.push('/')
                            }
                        )
                    } else {
                        props.setFeedback({message: props.idiom.report.success, type: "success", isOpen: true})
                        props.history.push('/')
                    }
                }
            )
        } else
            props.setFeedback({isOpen: true, type: "error", message: props.idiom.report.notFilled})
    }

    const addPic = (event: any) => {
        setPics(event.target.files);
    }

    const handleRelation = (event: any) => {
        if (event.key === 'Enter') {
            event.preventDefault();
            const val = event.target.value
            if (val !== '') {
                setReport({...report, related: [...report.related, val]})
                event.target.value = ''
            }
        }
    }

    const deleteRelation = (index: number) => {
        report.related.splice(index, 1)
        setReport({...report, related: report.related})
    }

    return (
        <div className='report-wrapper'>
            <p className='report-intro-wrapper'>{props.idiom.report.intro}</p>
            <p className='report-text-wrapper'>{props.idiom.report.text}</p>
            <Form>
                <Form.Group controlId="typeId">
                    <Form.Label>{props.idiom.report.type}</Form.Label>
                    <Form.Control style={{cursor: 'pointer'}} as="select" defaultValue={props.idiom.report.choose}
                                  onChange={changeReport}>
                        <option disabled>{props.idiom.report.choose}</option>
                        {props.idiom.report.options.map((s: string) => (
                            <option>{s}</option>
                        ))}
                    </Form.Control>
                </Form.Group>
                <Form.Group>
                    <Form.Label>{props.idiom.report.related}</Form.Label>
                    <Form.Control style={{resize: 'none'}} placeholder={props.idiom.report.related}
                                  onKeyPress={(event: any) => handleRelation(event)}/>
                        {report.related.map((r, index) => (
                            <Chip onDelete={() => deleteRelation(index)} style={ChipStyle} label={r}/>
                        ))}
                </Form.Group>
                <Form.Group controlId="descriptionId">
                    <Form.Label>{props.idiom.report.description}</Form.Label>
                    <Form.Control as="textarea" rows={10} placeholder={props.idiom.report.desc}
                                  onChange={changeReport}/>
                </Form.Group>
                <Form.Group>
                    <Form.Label>{props.idiom.report.file}</Form.Label>
                    <Form.File onChange={addPic} id="custom-file" accept="image/*" multiple
                               label={props.idiom.report.files} custom/>
                </Form.Group>
            </Form>
            <div className='feedback-needed-wrapper'>
                <span className='feedback-question-wrapper'>{props.idiom.report.feedback}</span>
                <Switch color="default" onChange={() => setReport({...report, feedback: !report.feedback})}/>
                {report.feedback ?
                    <span className='feedback-yes-wrapper'>{props.idiom.report.yes}</span>
                    :
                    <span className='feedback-no-wrapper'>{props.idiom.report.no}</span>
                }
            </div>
            <div className='report-buttons-flex'>
                <Button onClick={() => props.history.push('/')}>{props.idiom.report.cancel}</Button>
                <Button onClick={submit}>{props.idiom.report.submit}</Button>
            </div>
        </div>
    );
}

export default connect(stateToProps, feedbackToProps)(CreateReport)