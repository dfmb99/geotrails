import React, {FC, useEffect, useState} from 'react';
import {dispatchToProps, StateProps, stateToProps} from "../../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import {BadSentiment, Sentiments} from "../../../http/httpTypes";
import {getSentiments} from "../../../http/http";
import './Sentiment.css'
import {
    Dialog,
    DialogContent, DialogContentText,
    DialogTitle,
    Paper,
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableRow
} from "@material-ui/core";
import {AiOutlineMail} from "react-icons/all";

interface IProps extends StateProps, RouteComponentProps<any> {
    display: boolean
}

const Sentiment: FC<IProps> = (props) => {

    const [sentiments, setSentiment] = useState<Sentiments[]>([])
    const [open, setOpen] = useState<boolean>(false)
    const [display, setDisplay] = useState<boolean>(props.display)

    useEffect(() => {
        setDisplay(props.display)
    }, [props.display])

    useEffect(() => {
        if (props.token !== '' && display) {
            getSentiments(props.token, props.idiom.idiom, props.user, 0, 25).then(
                response => {
                    setSentiment(response.data.content)
                }
            )
        }
    }, [props.token, display])

    const avg = (sents: BadSentiment[]) => {
        let avg = 0
        sents.forEach((s) => avg += s.score)
        return (avg / sents.length).toFixed(3)
    }

    const openModal = () => {
        setOpen(true)
    }

    const closeModal = () => {
        setOpen(false)
    }

    return (
        <>
            <Paper className='sentiments-wrapper'>
                <Table stickyHeader>
                    <TableHead>
                        <TableRow className='sentiments-cells-wrapper'>
                            <TableCell>{props.idiom.sentiment.actions}</TableCell>
                            <TableCell>{props.idiom.sentiment.username}</TableCell>
                            <TableCell>{props.idiom.sentiment.id}</TableCell>
                            <TableCell>{props.idiom.sentiment.average}</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {sentiments.map((s) => (
                            <TableRow className='sentiments-cell-wrapper'>
                                <TableCell onClick={openModal} style={{fontSize: '2vmax', cursor: 'pointer'}}>
                                    <AiOutlineMail/>
                                </TableCell>
                                <TableCell>{s.owner}</TableCell>
                                <TableCell>{s.id}</TableCell>
                                <TableCell>{avg(s.occurrences)}</TableCell>
                            </TableRow>
                        ))}
                    </TableBody>
                </Table>
            </Paper>
            <Dialog open={open} onClose={closeModal}>
                <DialogTitle>{props.idiom.sentiment.decide}</DialogTitle>
                <DialogContent>
                    <DialogContentText>{props.idiom.sentiment.text}</DialogContentText>
                </DialogContent>
            </Dialog>
        </>
    )
}

export default connect(stateToProps, dispatchToProps)(Sentiment)
  