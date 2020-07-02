import React, {ChangeEvent, CSSProperties, FC, useEffect, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {feedbackToProps, StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {Report} from "../../../http/httpTypes";
import {getReport, updateReport} from "../../../http/http";
import './GetReport.css'
import {Button, Chip, createMuiTheme, Slider, Theme} from "@material-ui/core";
import {ThemeProvider} from '@material-ui/styles';
import {Form} from "react-bootstrap";
import Lightbox from "react-image-lightbox";

interface IProps extends RouteComponentProps<any>, StateProps {
}

const ChipStyle: CSSProperties = {
    margin: '1.2vh 0.5vh',
    backgroundColor: 'white',
    border: 'solid',
    borderWidth: '1px',
    color: '#3e8e41'
}

const themes: Theme[] = [createMuiTheme({
    overrides: {
        MuiSlider: {
            thumb: {
                color: "green",
            },
            track: {
                color: 'green'
            },
            rail: {
                color: 'green'
            }
        }
    }
}), createMuiTheme({
    overrides: {
        MuiSlider: {
            thumb: {
                color: "yellow",
            },
            track: {
                color: 'yellow'
            },
            rail: {
                color: 'yellow'
            }
        }
    }
}), createMuiTheme({
    overrides: {
        MuiSlider: {
            thumb: {
                color: "orange",
            },
            track: {
                color: 'orange'
            },
            rail: {
                color: 'orange'
            }
        }
    }
}), createMuiTheme({
    overrides: {
        MuiSlider: {
            thumb: {
                color: "red",
            },
            track: {
                color: 'red'
            },
            rail: {
                color: 'red'
            }
        }
    }
})]
const GetReport: FC<IProps> = (props) => {

    const id = props.match.params.id
    const [index, setIndex] = useState<number>(0)
    const [open, setOpen] = useState<boolean>(false)
    const [report, setReport] = useState<Report>({
        status: 0,
        owner: '',
        description: '',
        feedback: false,
        screenshots: [],
        type: '',
        related: []
    })

    useEffect(() => {
        console.log(props.token)
        if (props.token !== '')
            getReport(props.token, id, props.idiom.idiom).then(
                response => {
                    setReport(response.data)
                }
            )
    }, [props.token, id])

    const click = (index: number) => {
        const link = document.createElement('a');
        link.href = report.screenshots[index]
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
    }

    const changeReport = (event: any) => {
        const value = event.currentTarget.value
        const id = event.currentTarget.id
        switch (id) {
            case "typeId":

                break;
            case "answerId":
                setReport({...report, description: value})
                break;
        }
    }

    const valuetext = (value: number) => {
        return `${value}`
    }

    const swap = (event: any, newValue: number | number[]) => {
        setReport({...report, status: newValue as number})
    }

    const submit = () => {
        updateReport(props.token, report, props.idiom.idiom).then(
            response => {
                props.setFeedback({isOpen: true, type: "success", message: props.idiom.report.successEdit})
                props.history.push('/')
            }
        )
    }

    const openLightbox = (index: number) => {
        setIndex(index)
        setOpen(true)
    }

    return (
        <div className='get-report-wrapper'>
            <p className='intro-text-wrapper'>{props.idiom.report.getIntro}</p>
            <div className='submitted-report-wrapper'>
                {report.id !== undefined ?
                    <p>
                        <span className='id-bold-wrapper'>{props.idiom.report.id}</span>
                        {report.id}
                    </p>
                    : null}
                {report.related !== undefined &&
                <>
                    <span className='id-bold-wrapper'>{props.idiom.report.related + ':'}</span>
                    {report.related.map((r, index) => (
                        <Chip style={ChipStyle} label={r} onClick={() => props.history.push('/report/' + r)}/>
                    ))}
                </>}
                <p>
                    <span className='id-bold-wrapper'>{props.idiom.report.type + ': '}</span>
                    {report.type}
                </p>
                <p>
                    <span className='id-bold-wrapper'>{props.idiom.report.description + ': '}</span>
                    {report.description}
                </p>
            </div>

            {report.screenshots !== undefined && report.screenshots.length > 0 &&
                <>
                    <p className='intro-text-wrapper'>{props.idiom.report.screenshots}</p>
                    <div className='photo-button-wrapper'>
                        {report.screenshots.map((s, index) => (
                            <img style={{cursor: 'pointer'}}
                                 onClick={() => openLightbox(index)} className='img-resize-wrapper' src={s}/>
                        ))}
                    </div>
                </>
                }
            {props.role > 2 &&
            <>
                {report.feedback &&
                <>
                    <Form.Group controlId="answerId">
                        <Form.Label>{props.idiom.report.answer}</Form.Label>
                        <Form.Control as="textarea" rows={10} placeholder={props.idiom.report.desc}
                                      onChange={changeReport}/>
                    </Form.Group>
                </>}
                <p className='intro-text-wrapper'>{props.idiom.report.newStatus}</p>
                <ThemeProvider theme={themes[report.status - 1]}>
                    <Slider defaultValue={report.status} getAriaValueText={valuetext}
                            onChange={swap} valueLabelDisplay="auto" step={1} marks min={1} max={4}/>
                </ThemeProvider>
                <Button onClick={submit} className='last-button-wrapper'>{props.idiom.report.submit}</Button>
            </>}
            {open &&
            <Lightbox mainSrc={report.screenshots[index]} onCloseRequest={() => setOpen(false)}
                      nextSrc={report.screenshots[(index + 1) % report.screenshots.length]}
                      prevSrc={report.screenshots[(index + report.screenshots.length - 1) % report.screenshots.length]}
                      onMovePrevRequest={() => setIndex((index + report.screenshots.length - 1) % report.screenshots.length)}
                      onMoveNextRequest={() => setIndex((index + 1) % report.screenshots.length)}/>
            }
        </div>
    )
}

export default connect(stateToProps, feedbackToProps)(GetReport)
  